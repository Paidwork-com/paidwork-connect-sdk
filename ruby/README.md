# paidwork-connect

[![RubyGems](https://img.shields.io/gem/v/paidwork-connect?label=RubyGems&logo=rubygems&logoColor=white)](https://rubygems.org/gems/paidwork-connect)

Part of the [Paidwork Connect SDK](https://github.com/Paidwork-com/paidwork-connect-sdk). Add your app at [ads.paidwork.com/connect](https://ads.paidwork.com/connect) or [/offerwall](https://ads.paidwork.com/offerwall); you get your app's name for the link and a secret for your server.

```ruby
call = PaidworkConnect.verify_call(request.raw_post, request.headers["Paidwork-Signature"], secret) # raises InvalidCall
```

Offerwall calls (`reward`, `reversal`) also have `id`, `coins`, `offer`, `kind`, `your_share_usd` and more: add or take back `call.coins` once per `call.id`. `PaidworkConnect.offerwall_link(app, player)` makes the link.

Give the reward only from this call, once per player: the same event can come more than once. [Events and rules](https://github.com/Paidwork-com/paidwork-connect-sdk#2-on-your-server).
