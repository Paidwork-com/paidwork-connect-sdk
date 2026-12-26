# paidwork-connect

[![PyPI](https://img.shields.io/pypi/v/paidwork-connect?label=PyPI&logo=python&logoColor=white)](https://pypi.org/project/paidwork-connect/)

Part of the [Paidwork Connect SDK](https://github.com/Paidwork-com/paidwork-connect-sdk). Send your app for approval at [ads.paidwork.com/connect](https://ads.paidwork.com/connect); you get your app's name for the link and a secret for your server.

```python
from paidwork_connect import InvalidCall, verify_call

@app.post("/paidwork")
async def paidwork(request: Request):
    try:
        call = verify_call(await request.body(), request.headers.get("Paidwork-Signature"), SECRET)
    except InvalidCall:
        return Response(status_code=403)
    if call.event == "connected":
        await give_reward_once(call.player)
    return Response(status_code=200)
```

Give the reward only from this call, once per player: the same event can come more than once. [Events and rules](https://github.com/Paidwork-com/paidwork-connect-sdk#2-on-your-server).
