<?php
declare(strict_types=1);

namespace Paidwork\Connect;

final class Link
{
    /** The address of the connect page. $player is your own ID of the person, never a name or an email. */
    public static function for(string $app, string $player): string
    {
        if (preg_match('/\A[a-z0-9-]{2,40}\z/', $app) !== 1) {
            throw new \InvalidArgumentException('app: copy it from your link, for example "blockfox"');
        }
        if (preg_match('/\A[A-Za-z0-9_.:-]{1,100}\z/', $player) !== 1) {
            throw new \InvalidArgumentException('player: use 1-100 letters, digits and _ . : -');
        }
        return "https://www.paidwork.com/connect/$app?player=$player";
    }
}
