using System;
using System.IO;
using System.Text.Json;
using Paidwork.Connect;

namespace UnityEngine
{
    public static class Application
    {
        public static string Opened;
        public static void OpenURL(string url) { Opened = url; }
    }
}

public static class Check
{
    public static int Main()
    {
        int bad = 0, n = 0;
        foreach (var l in JsonDocument.Parse(File.ReadAllText("spec/vectors.json")).RootElement.GetProperty("links").EnumerateArray())
        {
            string got = null, wall = null;
            try
            {
                PaidworkConnect.Open(l.GetProperty("app").GetString(), l.GetProperty("player").GetString());
                got = UnityEngine.Application.Opened;
                PaidworkConnect.OpenOfferwall(l.GetProperty("app").GetString(), l.GetProperty("player").GetString());
                wall = UnityEngine.Application.Opened;
            }
            catch (ArgumentException)
            {
            }
            n++;
            if (got != l.GetProperty("url").GetString() || wall != got?.Replace("/connect/", "/wall/"))
            {
                bad++;
                Console.WriteLine("FAIL " + l);
            }
        }
        Console.WriteLine((n - bad) + " of " + n + " passed");
        return bad == 0 && n > 10 ? 0 : 1;
    }
}
