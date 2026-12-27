<?php
declare(strict_types=1);

namespace Paidwork\Connect;

final class Call
{
    /**
     * @param string $event  Connect: connected, active or disconnected. Offerwall: reward (add the coins) or reversal (take them back).
     *                       Both: test. New names may be added: ignore the ones you do not know.
     * @param string $player your own ID of the person, as you put it in the link
     * @param string|null $id           Offerwall: the number of the call, the same when it is repeated. Give coins once per id. The rest is null in Connect calls.
     * @param int|null    $coins        Offerwall: how much of your currency, never negative, also in a reversal. With real money: cents
     * @param string|null $currency     Offerwall: the name of your currency, or USD with real money
     * @param string|null $offerId      Offerwall: the ID of the offer, the same as in the API. Null for surveys
     * @param string|null $kind         Offerwall: game, survey or task; test for Send a test
     * @param string|null $yourShareUsd Offerwall: what you earned on this offer in US dollars, before the coins for the person, for example "1.400"
     * @param string|null $country      Offerwall: country of the person as two letters
     * @param string|null $amount       Offerwall with real money: what the person gets in US dollars, for example "0.98"
     * @param string|null $reverses     Offerwall, only in a reversal: the id of the reward that is taken back
     * @param bool        $test         true only in test calls
     */
    private function __construct(
        public readonly string $event,
        public readonly string $player,
        public readonly string $app,
        public readonly string $time,
        public readonly ?string $id,
        public readonly ?int $coins,
        public readonly ?string $currency,
        public readonly ?string $offer,
        public readonly ?string $offerId,
        public readonly ?string $kind,
        public readonly ?string $yourShareUsd,
        public readonly ?string $country,
        public readonly ?string $amount,
        public readonly ?string $reverses,
        public readonly bool $test,
    ) {
    }

    /**
     * Checks a call from Paidwork.
     *
     * @param string      $body      the raw request body: file_get_contents('php://input')
     * @param string|null $signature the Paidwork-Signature header: $_SERVER['HTTP_PAIDWORK_SIGNATURE'] ?? null
     * @throws InvalidCall when it must not be trusted
     */
    public static function verify(string $body, ?string $signature, #[\SensitiveParameter] string $secret, ?int $now = null, int $tolerance = 300): self
    {
        if ($secret === '') {
            throw new \InvalidArgumentException('secret is empty');
        }
        if (preg_match('/\At=([0-9]{1,12}),v1=([a-f0-9]{64})\z/', (string) $signature, $m) !== 1) {
            throw new InvalidCall('missing or malformed signature');
        }
        if (abs(($now ?? time()) - (int) $m[1]) > $tolerance) {
            throw new InvalidCall('too old');
        }
        if (!hash_equals(hash_hmac('sha256', $m[1] . '.' . $body, $secret), $m[2])) {
            throw new InvalidCall('wrong signature');
        }
        $d = json_decode($body, true);
        foreach (['event', 'player', 'app', 'time'] as $k) {
            if (!is_array($d) || !is_string($d[$k] ?? null)) {
                throw new InvalidCall('unexpected content');
            }
        }
        foreach (['id', 'currency', 'offer', 'offer_id', 'kind', 'your_share_usd', 'country', 'amount', 'reverses'] as $k) {
            $d[$k] ??= null;
            if ($d[$k] !== null && !is_string($d[$k])) {
                throw new InvalidCall('unexpected content');
            }
        }
        $coins = $d['coins'] ?? null;
        // Coins without their number or their amount cannot be given once.
        $needed = $d['event'] === 'reward' || $d['event'] === 'reversal';
        if (($coins !== null && (!is_int($coins) || $coins < 0)) || ($needed && ($coins === null || (string) $d['id'] === ''))) {
            throw new InvalidCall('unexpected content');
        }
        return new self(
            $d['event'], $d['player'], $d['app'], $d['time'], $d['id'], $coins, $d['currency'], $d['offer'], $d['offer_id'], $d['kind'],
            $d['your_share_usd'], $d['country'], $d['amount'], $d['reverses'], $d['event'] === 'test' || ($d['test'] ?? null) === true,
        );
    }
}
