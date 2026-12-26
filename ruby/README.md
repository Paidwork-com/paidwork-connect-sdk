# paidwork-connect

[![RubyGems](https://img.shields.io/gem/v/paidwork-connect?label=RubyGems&logo=rubygems&logoColor=white)](https://rubygems.org/gems/paidwork-connect)

Part of the [Paidwork Connect SDK](https://github.com/Paidwork-com/paidwork-connect-sdk). Send your app for approval at [ads.paidwork.com/connect](https://ads.paidwork.com/connect); you get your app's name for the link and a secret for your server.

```ruby
call = PaidworkConnect.verify_call(request.raw_post, request.headers["Paidwork-Signature"], secret) # raises InvalidCall
```

Give the reward only from this call, once per player: the same event can come more than once. [Events and rules](https://github.com/Paidwork-com/paidwork-connect-sdk#2-on-your-server).
