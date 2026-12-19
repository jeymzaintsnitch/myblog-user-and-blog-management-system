<?php

namespace App\Support;

use Carbon\Carbon;

/** Small display helpers used by the Blade views. */
class Fmt
{
    /** The API sends LocalDateTime (no zone) in UTC. */
    private static function parse(?string $iso): ?Carbon
    {
        return $iso ? Carbon::parse($iso, 'UTC') : null;
    }

    /** "5 minutes ago" */
    public static function ago(?string $iso): string
    {
        $date = self::parse($iso);

        return $date ? $date->diffForHumans() : '';
    }

    /** "Dec 3" or "Dec 3, 2026" */
    public static function date(?string $iso, bool $withYear = false): string
    {
        $date = self::parse($iso);

        return $date ? $date->timezone('Asia/Manila')->format($withYear ? 'M j, Y' : 'M j') : '';
    }
}
