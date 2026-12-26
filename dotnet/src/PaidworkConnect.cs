using System.Globalization;
using System.Security.Cryptography;
using System.Text;
using System.Text.Json;
using System.Text.RegularExpressions;

namespace Paidwork.Connect;

/// <summary>The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing.</summary>
public sealed class InvalidCallException(string message) : Exception(message);

/// <summary>What happened to one person of your app.</summary>
/// <param name="Event">connected, active, disconnected or test. New names may be added: ignore the ones you do not know.</param>
/// <param name="Player">Your own ID of the person, as you put it in the link.</param>
/// <param name="App">Your app's name in the link.</param>
/// <param name="Time">When it happened, ISO 8601.</param>
public sealed record Call(string Event, string Player, string App, string Time);

/// <summary>Verifies calls from Paidwork Connect and builds connect links.</summary>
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
            return new Call(values[0], values[1], values[2], values[3]);
        }
        catch (JsonException)
        {
            throw new InvalidCallException("not JSON");
        }
    }

    /// <summary>The address of the connect page. The player is your own ID of the person, never a name or an email.</summary>
    public static string Link(string app, string player)
    {
        if (!AppRegex().IsMatch(app))
        {
            throw new ArgumentException("Copy it from your link, for example \"blockfox\".", nameof(app));
        }
        if (!PlayerRegex().IsMatch(player))
        {
            throw new ArgumentException("Use 1-100 letters, digits and _ . : -", nameof(player));
        }
        return $"https://www.paidwork.com/connect/{app}?player={player}";
    }

    [GeneratedRegex(@"\At=([0-9]{1,12}),v1=([a-f0-9]{64})\z")]
    private static partial Regex SignatureRegex();

    [GeneratedRegex(@"\A[a-z0-9-]{2,40}\z")]
    private static partial Regex AppRegex();

    [GeneratedRegex(@"\A[A-Za-z0-9_.:-]{1,100}\z")]
    private static partial Regex PlayerRegex();
}
