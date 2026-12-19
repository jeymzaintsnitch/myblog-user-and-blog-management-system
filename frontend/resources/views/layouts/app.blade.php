<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>@yield('title', 'MyBlog') | MyBlog</title>
    <link rel="stylesheet" href="{{ asset('css/myblog.css') }}">
    @stack('head')
</head>
<body>
<header class="topbar">
    <div class="wrap topbar-in">
        <a class="brand" href="{{ route('users.index') }}">MyBlog</a>
        {{-- 2.7 item 6: the Trash link is in the menu on every page --}}
        <nav class="menu">
            <a href="{{ route('users.index') }}" class="{{ request()->routeIs('users.*') ? 'active' : '' }}">Users</a>
            <a href="{{ route('blogs.index') }}" class="{{ request()->routeIs('blogs.*') && ! request()->routeIs('blogs.create') ? 'active' : '' }}">Blogs</a>
            <a href="{{ route('blogs.create') }}" class="{{ request()->routeIs('blogs.create') ? 'active' : '' }}">New blog</a>
            <a href="{{ route('trash.index') }}" class="{{ request()->routeIs('trash.*') ? 'active' : '' }}">Trash</a>
        </nav>
    </div>
</header>

<main class="wrap page">
    @if (session('success'))
        <div class="alert alert-success" role="status">{{ session('success') }}</div>
    @endif
    @if (session('error'))
        <div class="alert alert-error" role="alert">{{ session('error') }}</div>
    @endif

    @yield('content')
</main>

{{-- 2.6 Delete confirmation dialog: one reusable component --}}
@include('partials.confirm-modal')

<script src="{{ asset('js/myblog.js') }}"></script>
@stack('scripts')
</body>
</html>
