@extends('layouts.app')

@section('title', 'Blogs')

@section('content')
    <div class="page-head">
        <h1 class="page-title">Blogs</h1>
        {{-- 1 New blog button --}}
        <a href="{{ route('blogs.create') }}" class="btn btn-dark">New blog</a>
    </div>

    {{-- 2 Search box, 3 Author filter, 4 Category filter, 5 Filter button --}}
    <form method="GET" action="{{ route('blogs.index') }}" class="filters">
        <input type="search" name="q" value="{{ request('q') }}" placeholder="Search title" class="grow">
        <select name="author_id">
            <option value="">All authors</option>
            @foreach ($authors as $author)
                <option value="{{ $author['id'] }}" @selected((string) request('author_id') === (string) $author['id'])>{{ $author['name'] }}</option>
            @endforeach
        </select>
        <select name="category_id">
            <option value="">All categories</option>
            @foreach ($categories as $category)
                <option value="{{ $category['id'] }}" @selected((string) request('category_id') === (string) $category['id'])>{{ $category['name'] }}</option>
            @endforeach
        </select>
        {{-- keeps the tag filter when it came from the blog detail page --}}
        @if ($activeTag)
            <input type="hidden" name="tag_id" value="{{ $activeTag['id'] }}">
        @endif
        <button type="submit" class="btn btn-dark">Filter</button>
        <a href="{{ route('blogs.index') }}" class="link-muted">Reset</a>
    </form>

    @if ($activeTag)
        <p class="muted small">Tag: <span class="chip">#{{ $activeTag['name'] }}</span>
            <a href="{{ route('blogs.index', request()->except(['tag_id', 'page'])) }}" class="link-muted">remove</a></p>
    @endif

    @if (count($blogs['items']) === 0)
        <p class="empty">No blogs found</p>
    @else
        <div class="cards">
            @foreach ($blogs['items'] as $blog)
                <article class="blog-card">
                    {{-- 6 Category label: not shown when there is no category --}}
                    @if ($blog['category'])
                        <span class="chip">{{ $blog['category']['name'] }}</span>
                    @endif
                    {{-- 7 Title --}}
                    <h2 class="card-title"><a href="{{ route('blogs.show', $blog['id']) }}">{{ $blog['title'] }}</a></h2>
                    {{-- 8 Short description (about 90 characters) --}}
                    <p class="card-desc">{{ \Illuminate\Support\Str::limit($blog['description'] ?? '', 90) }}</p>
                    <div class="card-foot">
                        {{-- 9 Author and date --}}
                        <span class="muted small">{{ $blog['author']['name'] }} &middot; {{ \App\Support\Fmt::date($blog['createdAt']) }}</span>
                        <span class="actions">
                            {{-- 10 Edit link, 11 Delete link --}}
                            <a href="{{ route('blogs.edit', $blog['id']) }}" class="link-blue">Edit</a>
                            <button type="button" class="link-red"
                                    data-confirm-action="{{ route('blogs.destroy', $blog['id']) }}"
                                    data-confirm-title="Delete blog?"
                                    data-confirm-message="&ldquo;{{ $blog['title'] }}&rdquo; will be moved to Trash. You can restore it later."
                                    data-confirm-label="Delete">Delete</button>
                        </span>
                    </div>
                </article>
            @endforeach
        </div>
    @endif

    {{-- 12 Pagination --}}
    @include('partials.pager', ['data' => $blogs])
@endsection
