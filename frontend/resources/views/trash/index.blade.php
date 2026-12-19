@extends('layouts.app')

@section('title', 'Trash')

@section('content')
    <h1 class="page-title">Trash</h1>

    {{-- 1 Users section --}}
    <h2 class="section-title">Users</h2>
    <ul class="trash-list">
        @forelse ($users as $user)
            <li>
                <span>
                    {{ $user['name'] }}
                    {{-- 2 Deleted time --}}
                    <span class="muted small">&middot; deleted {{ \App\Support\Fmt::ago($user['deletedAt']) }}</span>
                </span>
                <span class="actions">
                    {{-- 3 Restore link --}}
                    <form method="POST" action="{{ route('trash.users.restore', $user['id']) }}">
                        @csrf
                        <button type="submit" class="link-green">Restore</button>
                    </form>
                    {{-- 4 Delete forever --}}
                    <button type="button" class="link-red"
                            data-confirm-action="{{ route('trash.users.destroy', $user['id']) }}"
                            data-confirm-title="Delete user forever?"
                            data-confirm-message="{{ $user['name'] }} will be permanently removed. Their blogs and comments will be removed too. This cannot be undone."
                            data-confirm-label="Delete forever">Delete forever</button>
                </span>
            </li>
        @empty
            <li class="empty">No deleted users</li>
        @endforelse
    </ul>

    {{-- 5 Blogs section --}}
    <h2 class="section-title">Blogs</h2>
    <ul class="trash-list">
        @forelse ($blogs as $blog)
            <li>
                <span>
                    {{ $blog['title'] }}
                    <span class="muted small">&middot; by {{ $blog['author']['name'] }} &middot; deleted {{ \App\Support\Fmt::ago($blog['deletedAt']) }}</span>
                </span>
                <span class="actions">
                    <form method="POST" action="{{ route('trash.blogs.restore', $blog['id']) }}">
                        @csrf
                        <button type="submit" class="link-green">Restore</button>
                    </form>
                    <button type="button" class="link-red"
                            data-confirm-action="{{ route('trash.blogs.destroy', $blog['id']) }}"
                            data-confirm-title="Delete blog forever?"
                            data-confirm-message="&ldquo;{{ $blog['title'] }}&rdquo; will be permanently removed with its comments. This cannot be undone."
                            data-confirm-label="Delete forever">Delete forever</button>
                </span>
            </li>
        @empty
            <li class="empty">No deleted blogs</li>
        @endforelse
    </ul>
@endsection
