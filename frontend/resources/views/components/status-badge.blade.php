{{-- Reusable status badge (2.1 item 8): green for Active, grey for Inactive and "No status". --}}
@props(['status' => null])

@php
    $name = $status['name'] ?? 'No status';
    $class = $name === 'Active' ? 'badge-green' : 'badge-grey';
@endphp

<span class="badge {{ $class }}">{{ $name }}</span>
