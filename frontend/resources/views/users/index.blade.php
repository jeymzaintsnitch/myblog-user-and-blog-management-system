@extends('layouts.app')

@section('title', 'Users')

@section('content')
    <div class="page-head">
        <h1 class="page-title">Users</h1>
        {{-- 1 Add user button --}}
        <a href="{{ route('users.create') }}" class="btn btn-dark">Add user</a>
    </div>

    {{-- 3 Search box, 4 Status filter, 5 Filter button, 6 Reset link --}}
    <form method="GET" action="{{ route('users.index') }}" class="filters">
        <input type="search" name="q" value="{{ request('q') }}" placeholder="Search name or email" class="grow">
        <select name="status_id">
            <option value="">All statuses</option>
            @foreach ($statuses as $status)
                <option value="{{ $status['id'] }}" @selected((string) request('status_id') === (string) $status['id'])>{{ $status['name'] }}</option>
            @endforeach
        </select>
        <button type="submit" class="btn btn-dark">Filter</button>
        <a href="{{ route('users.index') }}" class="link-muted">Reset</a>
    </form>

    {{-- 7 Users table --}}
    <table class="table">
        <thead>
        <tr>
            <th>Name</th>
            <th>Email</th>
            <th>Status</th>
            <th>Blogs</th>
            <th></th>
        </tr>
        </thead>
        <tbody>
        @forelse ($users['items'] as $user)
            <tr>
                <td>{{ $user['name'] }}</td>
                <td>{{ $user['email'] }}</td>
                {{-- 8 Status badge --}}
                <td><x-status-badge :status="$user['status']" /></td>
                {{-- 9 Blog count --}}
                <td><span class="badge badge-blue">{{ $user['blogCount'] }} {{ \Illuminate\Support\Str::plural('post', $user['blogCount']) }}</span></td>
                <td class="cell-right"><span class="actions">
                    {{-- 10 Edit link, 11 Delete link --}}
                    <a href="{{ route('users.edit', $user['id']) }}" class="link-blue">Edit</a>
                    <button type="button" class="link-red"
                            data-confirm-action="{{ route('users.destroy', $user['id']) }}"
                            data-confirm-title="Delete user?"
                            data-confirm-message="{{ $user['name'] }} will be moved to Trash. You can restore it later."
                            data-confirm-label="Delete">Delete</button>
                    </span></td>
            </tr>
        @empty
            <tr><td colspan="5" class="empty">No users found</td></tr>
        @endforelse
        </tbody>
    </table>

    <p class="muted small">{{ $users['totalItems'] }} {{ \Illuminate\Support\Str::plural('user', $users['totalItems']) }}</p>

    @include('partials.pager', ['data' => $users])
@endsection
