"""Paidwork Connect and Offerwall: verify calls from Paidwork and build links."""

from __future__ import annotations

import hashlib
import hmac
import json
import re
import time
from dataclasses import dataclass
from typing import Optional, Union

__all__ = ["Call", "InvalidCall", "connect_link", "offerwall_link", "verify_call"]


class InvalidCall(Exception):
    """The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing."""


@dataclass(frozen=True)
class Call:
    event: str
    """Connect: connected, active or disconnected. Offerwall: reward (add the coins) or reversal (take them back).
    Both: test. New names may be added: ignore the ones you do not know."""
    player: str
    """Your own ID of the person, as you put it in the link."""
    app: str
    time: str
    id: Optional[str] = None
    """Offerwall: the number of the call, the same when it is repeated. Give coins once per id. The rest is None in Connect calls."""
    coins: Optional[int] = None
    """Offerwall: how much of your currency, never negative, also in a reversal. With real money: cents."""
    currency: Optional[str] = None
    """Offerwall: the name of your currency, or USD with real money."""
    offer: Optional[str] = None
    """Offerwall: the name of the offer."""
    offer_id: Optional[str] = None
    """Offerwall: the ID of the offer, the same as in the API. None for surveys."""
    kind: Optional[str] = None
    """Offerwall: game, survey or task; test for Send a test."""
    your_share_usd: Optional[str] = None
    """Offerwall: what you earned on this offer in US dollars, before the coins for the person, for example "1.400"."""
    country: Optional[str] = None
    """Offerwall: country of the person as two letters."""
    amount: Optional[str] = None
    """Offerwall with real money: what the person gets in US dollars, for example "0.98"."""
    reverses: Optional[str] = None
    """Offerwall, only in a reversal: the id of the reward that is taken back."""
    test: bool = False
    """True only in test calls."""


_TEXT = ("id", "currency", "offer", "offer_id", "kind", "your_share_usd", "country", "amount", "reverses")


def verify_call(
    body: Union[bytes, str],
    signature: Optional[str],
    secret: str,
    *,
    now: Optional[float] = None,
    tolerance: int = 300,
) -> Call:
    """Check a call. ``body`` is the raw request body, ``signature`` the Paidwork-Signature header."""
    if not secret:
        raise ValueError("secret is empty")
    raw = body.encode() if isinstance(body, str) else bytes(body)
    parts = re.fullmatch(r"t=([0-9]{1,12}),v1=([a-f0-9]{64})", signature or "")
    if parts is None:
        raise InvalidCall("missing or malformed signature")
    if abs((time.time() if now is None else now) - int(parts[1])) > tolerance:
        raise InvalidCall("too old")
    expected = hmac.new(secret.encode(), parts[1].encode() + b"." + raw, hashlib.sha256).hexdigest()
    if not hmac.compare_digest(expected, parts[2]):
        raise InvalidCall("wrong signature")
    try:
        data = json.loads(raw)
    except ValueError:
        raise InvalidCall("not JSON") from None
    values = [data.get(k) for k in ("event", "player", "app", "time")] if isinstance(data, dict) else []
    if not values or not all(isinstance(v, str) for v in values):
        raise InvalidCall("unexpected content")
    text = {k: data.get(k) for k in _TEXT}
    coins = data.get("coins")
    event = values[0]
    if (
        not all(v is None or isinstance(v, str) for v in text.values())
        or not (coins is None or (type(coins) is int and coins >= 0))
        # Coins without their number or their amount cannot be given once.
        or (event in ("reward", "reversal") and (not text["id"] or coins is None))
    ):
        raise InvalidCall("unexpected content")
    return Call(*values, coins=coins, test=event == "test" or data.get("test") is True, **text)


def connect_link(app: str, player: str) -> str:
    """The address of the connect page. ``player`` is your own ID of the person, never a name or an email."""
    return _link("connect", app, player)


def offerwall_link(app: str, player: str) -> str:
    """The address of your offerwall. For an iframe on your website add ``&in=frame``."""
    return _link("wall", app, player)


def _link(page: str, app: str, player: str) -> str:
    if not re.fullmatch(r"[a-z0-9-]{2,40}", app):
        raise ValueError('app: copy it from your link, for example "blockfox"')
    if not re.fullmatch(r"[A-Za-z0-9_.:-]{1,100}", player):
        raise ValueError("player: use 1-100 letters, digits and _ . : -")
    return f"https://www.paidwork.com/{page}/{app}?player={player}"
