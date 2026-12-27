using System.Globalization;
using System.Security.Cryptography;
using System.Text;
using System.Text.Json;
using System.Text.RegularExpressions;

namespace Paidwork.Connect;

/// <summary>The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing.</summary>
public sealed class InvalidCallException(string message) : Exception(message);

/// <summary>What happened to one person of your app.</summary>
/// <param name="Event">Connect: connected, active or disconnected. Offerwall: reward (add the coins) or reversal (take them back). Both: test. New names may be added: ignore the ones you do not know.</param>
/// <param name="Player">Your own ID of the person, as you put it in the link.</param>
/// <param name="App">Your app's name in the link.</param>
/// <param name="Time">When it happened, ISO 8601.</param>
public sealed record Call(string Event, string Player, string App, string Time)
{
    /// <summary>Offerwall: the number of the call, the same when it is repeated. Give coins once per id. This and the fields below are null in Connect calls.</summary>
    public string? Id { get; init; }

    /// <summary>Offerwall: how much of your currency, never negative, also in a reversal. With real money: cents.</summary>
    public long? Coins { get; init; }

    /// <summary>Offerwall: the name of your currency, or USD with real money.</summary>
    public string? Currency { get; init; }

    /// <summary>Offerwall: the name of the offer.</summary>
    public string? Offer { get; init; }

    /// <summary>Offerwall: the ID of the offer, the same as in the API. Null for surveys.</summary>
    public string? OfferId { get; init; }

    /// <summary>Offerwall: game, survey or task; test for Send a test.</summary>
    public string? Kind { get; init; }

    /// <summary>Offerwall: what you earned on this offer in US dollars, before the coins for the person, for example "1.400".</summary>
    public string? YourShareUsd { get; init; }

    /// <summary>Offerwall: country of the person as two letters.</summary>
    public string? Country { get; init; }

    /// <summary>Offerwall with real money: what the person gets in US dollars, for example "0.98".</summary>
    public string? Amount { get; init; }

    /// <summary>Offerwall, only in a reversal: the id of the reward that is taken back.</summary>
    public string? Reverses { get; init; }

    /// <summary>True only in test calls.</summary>
    public bool Test { get; init; }
}

/// <summary>Verifies calls from Paidwork Connect and the offerwall, and builds links.</summary>
public static partial class PaidworkConnect
{
    /// <summary>Checks a call.</summary>
    /// <param name="body">The raw request body.</param>
    /// <param name="signature">The Paidwork-Signature header.</param>
    /// <param name="secret">Your app's secret.</param>
    /// <param name="now">The clock, for tests.</param>
    /// <exception cref="InvalidCallException">The call must not be trusted.</exception>
    public static Call VerifyCall(ReadOnlySpan<byte> body, string? signature, string secret, DateTimeOffset? now = null)
    {
        ArgumentException.ThrowIfNullOrEmpty(secret);
        var m = SignatureRegex().Match(signature ?? "");
        if (!m.Success)
        {
            throw new InvalidCallException("missing or malformed signature");
        }
        var sent = long.Parse(m.Groups[1].Value, CultureInfo.InvariantCulture);
        if (Math.Abs((now ?? DateTimeOffset.UtcNow).ToUnixTimeSeconds() - sent) > 300)
        {
            throw new InvalidCallException("too old");
        }
        using var mac = IncrementalHash.CreateHMAC(HashAlgorithmName.SHA256, Encoding.UTF8.GetBytes(secret));
        mac.AppendData(Encoding.ASCII.GetBytes(m.Groups[1].Value + "."));
        mac.AppendData(body);
        if (!CryptographicOperations.FixedTimeEquals(mac.GetHashAndReset(), Convert.FromHexString(m.Groups[2].Value)))
        {
            throw new InvalidCallException("wrong signature");
        }
        try
        {
            using var json = JsonDocument.Parse(body.ToArray());
            var values = new string[4];
            string[] names = ["event", "player", "app", "time"];
            for (var i = 0; i < names.Length; i++)
            {
                if (json.RootElement.ValueKind != JsonValueKind.Object
                    || !json.RootElement.TryGetProperty(names[i], out var v) || v.ValueKind != JsonValueKind.String)
                {
                    throw new InvalidCallException("unexpected content");
                }
                values[i] = v.GetString()!;
            }
            var root = json.RootElement;
            string? Text(string name) => !root.TryGetProperty(name, out var v) || v.ValueKind == JsonValueKind.Null ? null
                : v.ValueKind == JsonValueKind.String ? v.GetString() : throw new InvalidCallException("unexpected content");
            long? coins = null;
            if (root.TryGetProperty("coins", out var c) && c.ValueKind != JsonValueKind.Null)
            {
                coins = c.ValueKind == JsonValueKind.Number && c.TryGetInt64(out var n) && n >= 0 ? n : throw new InvalidCallException("unexpected content");
            }
            var call = new Call(values[0], values[1], values[2], values[3])
            {
                Id = Text("id"),
                Coins = coins,
                Currency = Text("currency"),
                Offer = Text("offer"),
                OfferId = Text("offer_id"),
                Kind = Text("kind"),
                YourShareUsd = Text("your_share_usd"),
                Country = Text("country"),
                Amount = Text("amount"),
                Reverses = Text("reverses"),
                Test = values[0] == "test" || (root.TryGetProperty("test", out var t) && t.ValueKind == JsonValueKind.True),
            };
            // Coins without their number or their amount cannot be given once.
            if (call.Event is "reward" or "reversal" && (string.IsNullOrEmpty(call.Id) || call.Coins is null))
            {
                throw new InvalidCallException("unexpected content");
            }
            return call;
        }
        catch (JsonException)
        {
            throw new InvalidCallException("not JSON");
        }
    }

    /// <summary>The address of the connect page. The player is your own ID of the person, never a name or an email.</summary>
    public static string Link(string app, string player) => Link("connect", app, player);

    /// <summary>The address of your offerwall. For an iframe on your website add &amp;in=frame.</summary>
    public static string OfferwallLink(string app, string player) => Link("wall", app, player);

    private static string Link(string page, string app, string player)
    {
        if (!AppRegex().IsMatch(app))
        {
            throw new ArgumentException("Copy it from your link, for example \"blockfox\".", nameof(app));
        }
        if (!PlayerRegex().IsMatch(player))
        {
            throw new ArgumentException("Use 1-100 letters, digits and _ . : -", nameof(player));
        }
        return $"https://www.paidwork.com/{page}/{app}?player={player}";
    }

    [GeneratedRegex(@"\At=([0-9]{1,12}),v1=([a-f0-9]{64})\z")]
    private static partial Regex SignatureRegex();

    [GeneratedRegex(@"\A[a-z0-9-]{2,40}\z")]
    private static partial Regex AppRegex();

    [GeneratedRegex(@"\A[A-Za-z0-9_.:-]{1,100}\z")]
    private static partial Regex PlayerRegex();
}
