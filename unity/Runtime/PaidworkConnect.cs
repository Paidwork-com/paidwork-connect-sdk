using System;
using System.Text.RegularExpressions;
using UnityEngine;

namespace Paidwork.Connect
{
    /// <summary>Opens the page where a player connects a Paidwork account, and your offerwall. Your server learns the result.</summary>
    public static class PaidworkConnect
    {
        /// <summary>The address of the connect page.</summary>
        /// <param name="app">Your app's name in the link, from Connect in the Paidwork Ads dashboard.</param>
        /// <param name="player">Your own ID of the player: letters, digits and _ . : - (1-100). Never a name or an email.</param>
        public static string Link(string app, string player)
        {
            return Link("connect", app, player);
        }

        /// <summary>The address of your offerwall, with the same rules as Link.</summary>
        public static string OfferwallLink(string app, string player)
        {
            return Link("wall", app, player);
        }

        private static string Link(string page, string app, string player)
        {
            if (app == null || !Regex.IsMatch(app, @"\A[a-z0-9-]{2,40}\z"))
            {
                throw new ArgumentException("Copy it from your link, for example \"blockfox\".", nameof(app));
            }
            if (player == null || !Regex.IsMatch(player, @"\A[A-Za-z0-9_.:-]{1,100}\z"))
            {
                throw new ArgumentException("Use 1-100 letters, digits and _ . : -", nameof(player));
            }
            return "https://www.paidwork.com/" + page + "/" + app + "?player=" + player;
        }

        /// <summary>Opens the connect page in the browser. Call it from your button.</summary>
        public static void Open(string app, string player)
        {
            Application.OpenURL(Link(app, player));
        }

        /// <summary>Opens your offerwall in the browser. Call it from your button.</summary>
        public static void OpenOfferwall(string app, string player)
        {
            Application.OpenURL(OfferwallLink(app, player));
        }
    }
}
