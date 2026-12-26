using System.Text;
using System.Text.Json;
using Paidwork.Connect;

// Run from the repository root: dotnet run --project dotnet/tests
var spec = JsonDocument.Parse(File.ReadAllText("spec/vectors.json")).RootElement;
var secret = spec.GetProperty("secret").GetString()!;
var now = DateTimeOffset.FromUnixTimeSeconds(spec.GetProperty("now").GetInt64());
var bad = 0;
var n = 0;
void Check(string name, bool ok)
{
    n++;
    bad += ok ? 0 : 1;
    if (!ok) Console.WriteLine($"FAIL {name}");
}
bool Throws<T>(Action f) where T : Exception
{
    try { f(); } catch (T) { return true; }
    return false;
}
foreach (var c in spec.GetProperty("calls").EnumerateArray())
{
    var body = Encoding.UTF8.GetBytes(c.GetProperty("body").GetString()!);
    var signature = c.GetProperty("signature").GetString();
    Call Run() => PaidworkConnect.VerifyCall(body, signature, secret, now);
    var name = c.GetProperty("name").GetString()!;
    Check(name, c.GetProperty("valid").GetBoolean()
        ? Run().Event == c.GetProperty("event").GetString() && Run().Player == c.GetProperty("player").GetString()
        : Throws<InvalidCallException>(() => Run()));
}
foreach (var l in spec.GetProperty("links").EnumerateArray())
{
    string app = l.GetProperty("app").GetString()!, player = l.GetProperty("player").GetString()!;
    var url = l.GetProperty("url").GetString();
    Check($"{app} {player}", url != null ? PaidworkConnect.Link(app, player) == url : Throws<ArgumentException>(() => PaidworkConnect.Link(app, player)));
}
Check("no header", Throws<InvalidCallException>(() => PaidworkConnect.VerifyCall("{}"u8, null, "x")));
Check("empty secret", Throws<ArgumentException>(() => PaidworkConnect.VerifyCall("{}"u8, null, "")));
Console.WriteLine($"{n - bad} of {n} passed");
return bad == 0 && n > 30 ? 0 : 1;
