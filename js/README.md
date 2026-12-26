# paidwork-connect

[![npm](https://img.shields.io/npm/v/paidwork-connect?label=npm&logo=npm&logoColor=white)](https://www.npmjs.com/package/paidwork-connect)

Part of the [Paidwork Connect SDK](https://github.com/Paidwork-com/paidwork-connect-sdk). Send your app for approval at [ads.paidwork.com/connect](https://ads.paidwork.com/connect); you get your app's name for the link and a secret for your server.

```
npm install paidwork-connect
```

**React Native**

```js
import { openConnect } from 'paidwork-connect/react-native';

<Button title="Connect Paidwork, get 500 coins" onPress={() => openConnect('blockfox', player.id)} />
```

**Web**

```html
<button id="connect">Connect Paidwork, get 500 coins</button>
<script type="module">
  import { openConnect } from 'https://cdn.jsdelivr.net/gh/Paidwork-com/paidwork-connect-sdk@1.0.0/js/index.js';
  document.getElementById('connect').onclick = () => openConnect('blockfox', '88120');
</script>
```

**Node.js**

```js
import express from 'express';
import { verifyCall, InvalidCallError } from 'paidwork-connect/server';

app.post('/paidwork', express.raw({ type: 'application/json' }), async (req, res) => {
  let call;
  try {
    call = verifyCall(req.body, req.get('Paidwork-Signature'), process.env.PAIDWORK_SECRET);
  } catch (e) {
    if (e instanceof InvalidCallError) return res.sendStatus(403);
    throw e;
  }
  if (call.event === 'connected') await giveRewardOnce(call.player);
  res.sendStatus(200);
});
```

Give the reward only from this call, once per player: the same event can come more than once. [Events and rules](https://github.com/Paidwork-com/paidwork-connect-sdk#2-on-your-server).
