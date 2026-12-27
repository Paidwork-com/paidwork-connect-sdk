# Paidwork.Connect

[![NuGet](https://img.shields.io/nuget/v/Paidwork.Connect?label=NuGet&logo=nuget&logoColor=white)](https://www.nuget.org/packages/Paidwork.Connect)

Part of the [Paidwork Connect SDK](https://github.com/Paidwork-com/paidwork-connect-sdk). Add your app at [ads.paidwork.com/connect](https://ads.paidwork.com/connect) or [/offerwall](https://ads.paidwork.com/offerwall); you get your app's name for the link and a secret for your server.

```csharp
var call = PaidworkConnect.VerifyCall(body, Request.Headers["Paidwork-Signature"], secret); // throws InvalidCallException
```

Offerwall calls (`reward`, `reversal`) also have `Id`, `Coins`, `Offer`, `Kind`, `YourShareUsd` and more: add or take back `call.Coins` once per `call.Id`. `PaidworkConnect.OfferwallLink(app, player)` makes the link.

Give the reward only from this call, once per player: the same event can come more than once. [Events and rules](https://github.com/Paidwork-com/paidwork-connect-sdk#2-on-your-server).
