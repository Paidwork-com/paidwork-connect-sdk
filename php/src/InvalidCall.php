<?php
declare(strict_types=1);

namespace Paidwork\Connect;

/** The call did not come from Paidwork, is too old, or cannot be read. Answer 403 and do nothing. */
final class InvalidCall extends \RuntimeException
{
}
