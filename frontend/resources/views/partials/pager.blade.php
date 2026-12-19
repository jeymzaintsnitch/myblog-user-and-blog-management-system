{{-- Page links that keep the current search and filters. Needs $data with currentPage and totalPages. --}}
@if ($data['totalPages'] > 1)
    <nav class="pager" aria-label="Pages">
        @if ($data['currentPage'] > 1)
            <a href="{{ request()->fullUrlWithQuery(['page' => $data['currentPage'] - 1]) }}">&lsaquo;</a>
        @endif

        @for ($p = 1; $p <= $data['totalPages']; $p++)
            @if ($p === $data['currentPage'])
                <span class="current">{{ $p }}</span>
            @else
                <a href="{{ request()->fullUrlWithQuery(['page' => $p]) }}">{{ $p }}</a>
            @endif
        @endfor

        @if ($data['currentPage'] < $data['totalPages'])
            <a href="{{ request()->fullUrlWithQuery(['page' => $data['currentPage'] + 1]) }}">&rsaquo;</a>
        @endif
    </nav>
@endif
