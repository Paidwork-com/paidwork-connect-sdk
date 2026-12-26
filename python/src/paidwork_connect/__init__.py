"""Paidwork Connect: verify calls from Paidwork and build connect links."""

from __future__ import annotations

import hashlib
import hmac
import json
import re
import time
from dataclasses import dataclass
from typing import Optional, Union

__all__ = ["Call", "InvalidCall", "connect_link", "verify_call"]


class InvalidCall(Exception):
    """The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing."""


@dataclass(frozen=True)
class Call:
    event: str
    """connected, active, disconnected or test. New names may be added: ignore the ones you do not know."""
    player: str
    """Your own ID of the person, as you put it in the link."""
    app: str
    time: str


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
    return Call(*values)


def connect_link(app: str, player: str) -> str:
    """The address of the connect page. ``player`` is your own ID of the person, never a name or an email."""
    if not re.fullmatch(r"[a-z0-9-]{2,40}", app):
        raise ValueError('app: copy it from your link, for example "blockfox"')
    if not re.fullmatch(r"[A-Za-z0-9_.:-]{1,100}", player):
        raise ValueError("player: use 1-100 letters, digits and _ . : -")
    return f"https://www.paidwork.com/connect/{app}?player={player}"
