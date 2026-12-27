# Paidwork Connect for Unity

Part of the [Paidwork Connect SDK](https://github.com/Paidwork-com/paidwork-connect-sdk). Add your app at [ads.paidwork.com/connect](https://ads.paidwork.com/connect) or [/offerwall](https://ads.paidwork.com/offerwall); you get your app's name for the link and a secret for your server.

In Package Manager: Add package from git URL:
`https://github.com/Paidwork-com/paidwork-connect-sdk.git?path=/unity#1.1.0`

```csharp
using Paidwork.Connect;

public void OnConnectButton() => PaidworkConnect.Open("blockfox", player.Id);
public void OnEarnButton() => PaidworkConnect.OpenOfferwall("blockfox", player.Id);
```

`player` is your own ID of the person: 1-100 letters, digits and `_ . : -`. Never a name or an email. Your server gets a signed call when the person connects: [how to check it](https://github.com/Paidwork-com/paidwork-connect-sdk#2-on-your-server).
