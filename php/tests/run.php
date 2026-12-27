<?php
declare(strict_types=1);

use Paidwork\Connect\{Call, InvalidCall, Link};

foreach (['InvalidCall', 'Call', 'Link'] as $c) {
    require __DIR__ . "/../src/$c.php";
}
$spec = json_decode((string) file_get_contents(__DIR__ . '/../../spec/vectors.json'), true, 16, JSON_THROW_ON_ERROR);
$bad = 0;
$check = static function (string $name, bool $ok) use (&$bad): void {
    echo $ok ? 'ok   ' : 'FAIL ', $name, "\n";
    $bad += $ok ? 0 : 1;
};
$throws = static function (string $class, callable $f): bool {
    try {
        $f();
    } catch (\Throwable $e) {
        return $e instanceof $class;
    }
    return false;
};
$fields = static fn (Call $c): array => [
    'id' => $c->id, 'coins' => $c->coins, 'currency' => $c->currency, 'offer' => $c->offer, 'offer_id' => $c->offerId, 'kind' => $c->kind,
    'your_share_usd' => $c->yourShareUsd, 'country' => $c->country, 'amount' => $c->amount, 'reverses' => $c->reverses, 'test' => $c->test,
];
foreach ($spec['calls'] as $c) {
    $run = static fn (): Call => Call::verify($c['body'], $c['signature'], $spec['secret'], $spec['now']);
    $check('call: ' . $c['name'], $c['valid'] ? $run()->event === $c['event'] && $run()->player === $c['player'] && $fields($run()) === $c['fields'] : $throws(InvalidCall::class, $run));
}
foreach ($spec['links'] as $l) {
    $run = static fn (): string => Link::for($l['app'], $l['player']);
    $check('link: ' . json_encode([$l['app'], $l['player']]), $l['url'] !== null ? $run() === $l['url'] && Link::offerwall($l['app'], $l['player']) === str_replace('/connect/', '/wall/', $l['url']) : $throws(\InvalidArgumentException::class, $run));
}
$check('iframe', Link::offerwall('blockfox', '1', true) === 'https://www.paidwork.com/wall/blockfox?player=1&in=frame');
$check('no header', $throws(InvalidCall::class, static fn () => Call::verify('{}', null, 'x')));
$check('empty secret', $throws(\InvalidArgumentException::class, static fn () => Call::verify('{}', null, '')));
exit($bad === 0 ? 0 : 1);
