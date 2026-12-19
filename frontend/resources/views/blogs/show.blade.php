@extends('layouts.app')

@section('title', $blog['title'])

@section('content')
    <article class="card article">
        {{-- 1 Blog title --}}
        <h1 class="article-title">{{ $blog['title'] }}</h1>

        {{-- 2 Meta line: author, category, tags, date. Each tag filters the Blogs list. --}}
        <p class="meta">
            <span>{{ $blog['author']['name'] }}</span>
            @if ($blog['category'])
                <span class="chip">{{ $blog['category']['name'] }}</span>
            @endif
            @foreach ($blog['tags'] as $tag)
                <a class="chip chip-tag" href="{{ route('blogs.index', ['tag_id' => $tag['id']]) }}">#{{ $tag['name'] }}</a>
            @endforeach
            <span class="muted">&middot; {{ \App\Support\Fmt::date($blog['createdAt'], true) }}</span>
        </p>

        {{-- 3 Blog body: the API already cleaned the HTML, so it is safe to print as HTML --}}
        <div class="article-body">{!! $blog['body'] !!}</div>

        <p class="actions">
            <a href="{{ route('blogs.edit', $blog['id']) }}" class="link-blue">Edit</a>
            <button type="button" class="link-red"
                    data-confirm-action="{{ route('blogs.destroy', $blog['id']) }}"
                    data-confirm-title="Delete blog?"
                    data-confirm-message="&ldquo;{{ $blog['title'] }}&rdquo; will be moved to Trash. You can restore it later."
                    data-confirm-label="Delete">Delete</button>
        </p>
    </article>

    {{-- 4 Comments heading --}}
    <h2 class="section-title">Comments ({{ count($comments) }})</h2>

    {{-- 5 Comment item (newest first, as sent by the API) --}}
    @forelse ($comments as $comment)
        <div class="card comment">
            <div class="comment-head">
                <span><strong>{{ $comment['commenter']['name'] }}</strong>
                    <span class="muted small">&middot; {{ \App\Support\Fmt::ago($comment['createdAt']) }}</span></span>
                {{-- 6 Delete comment (permanent) --}}
                <button type="button" class="link-red"
                        data-confirm-action="{{ route('comments.destroy', $comment['id']) }}"
                        data-confirm-title="Delete comment?"
                        data-confirm-message="This comment will be permanently removed. This cannot be undone."
                        data-confirm-label="Delete">Delete</button>
            </div>
            <p class="comment-body">{{ $comment['body'] }}</p>
        </div>
    @empty
        <p class="empty">No comments yet</p>
    @endforelse

    {{-- 7 Comment as, 8 Comment text, 9 Post comment --}}
    <form method="POST" action="{{ route('comments.store', $blog['id']) }}" class="card form">
        @csrf
        <div class="field">
            <label for="userId">Comment as</label>
            <select id="userId" name="userId" class="@error('userId') is-invalid @enderror">
                <option value="">Choose a user</option>
                @foreach ($users as $user)
                    <option value="{{ $user['id'] }}" @selected((string) old('userId') === (string) $user['id'])>{{ $user['name'] }}</option>
                @endforeach
            </select>
            @error('userId') <p class="field-error">{{ $message }}</p> @enderror
        </div>
        <div class="field">
            <label for="body">Comment</label>
            <textarea id="body" name="body" rows="3" maxlength="1000" placeholder="Write a comment" class="@error('body') is-invalid @enderror">{{ old('body') }}</textarea>
            @error('body') <p class="field-error">{{ $message }}</p> @enderror
        </div>
        <div class="form-actions">
            <button type="submit" class="btn btn-dark">Post comment</button>
        </div>
    </form>
@endsection
