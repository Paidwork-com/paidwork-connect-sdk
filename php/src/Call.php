<?php
declare(strict_types=1);

namespace Paidwork\Connect;

final class Call
{
    /**
     * @param string $event  connected, active, disconnected or test. New names may be added: ignore the ones you do not know.
     * @param string $player your own ID of the person, as you put it in the link
     */
    private function __construct(
        public readonly string $event,
        public readonly string $player,
        public readonly string $app,
        public readonly string $time,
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
        return new self($d['event'], $d['player'], $d['app'], $d['time']);
    }
}
