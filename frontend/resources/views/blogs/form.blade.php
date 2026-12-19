@extends('layouts.app')

@section('title', $blog ? 'Edit blog' : 'Create blog')

@push('head')
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/quill@1.3.7/dist/quill.snow.css">
@endpush

@section('content')
    <h1 class="page-title">{{ $blog ? 'Edit blog' : 'Create blog' }}</h1>

    @php
        // ticked tags: what was typed before an error, otherwise what the blog already has
        $selectedTags = old('tagIds', $blog ? array_column($blog['tags'], 'id') : []);
        $selectedTags = array_map('strval', $selectedTags);
    @endphp

    <form method="POST" id="blogForm" action="{{ $blog ? route('blogs.update', $blog['id']) : route('blogs.store') }}" class="card form">
        @csrf
        @if ($blog)
            @method('PUT')
        @endif

        <div class="row-2">
            {{-- 1 Author drop-down (required) --}}
            <div class="field">
                <label for="userId">Author</label>
                <select id="userId" name="userId" class="@error('userId') is-invalid @enderror">
                    <option value="">Choose an author</option>
                    @foreach ($authors as $author)
                        <option value="{{ $author['id'] }}" @selected((string) old('userId', $blog['author']['id'] ?? '') === (string) $author['id'])>{{ $author['name'] }}</option>
                    @endforeach
                </select>
                @error('userId') <p class="field-error">{{ $message }}</p> @enderror
            </div>

            {{-- 2 Category drop-down (optional) --}}
            <div class="field">
                <label for="categoryId">Category</label>
                <select id="categoryId" name="categoryId">
                    <option value="">No category</option>
                    @foreach ($categories as $category)
                        <option value="{{ $category['id'] }}" @selected((string) old('categoryId', $blog['category']['id'] ?? '') === (string) $category['id'])>{{ $category['name'] }}</option>
                    @endforeach
                </select>
                @error('categoryId') <p class="field-error">{{ $message }}</p> @enderror
            </div>
        </div>

        {{-- 3 Title field --}}
        <div class="field">
            <label for="title">Title</label>
            <input id="title" type="text" name="title" maxlength="255" value="{{ old('title', $blog['title'] ?? '') }}" class="@error('title') is-invalid @enderror">
            @error('title') <p class="field-error">{{ $message }}</p> @enderror
        </div>

        {{-- 4 Description field --}}
        <div class="field">
            <label for="description">Description</label>
            <input id="description" type="text" name="description" maxlength="255" value="{{ old('description', $blog['description'] ?? '') }}" class="@error('description') is-invalid @enderror">
            @error('description') <p class="field-error">{{ $message }}</p> @enderror
        </div>

        {{-- 5 Tags (check boxes) --}}
        <div class="field">
            <span class="label">Tags</span>
            <div class="checks">
                @foreach ($tags as $tag)
                    <label class="check">
                        <input type="checkbox" name="tagIds[]" value="{{ $tag['id'] }}" @checked(in_array((string) $tag['id'], $selectedTags, true))>
                        #{{ $tag['name'] }}
                    </label>
                @endforeach
            </div>
        </div>

        {{-- 6 Editor toolbar and 7 Editor area --}}
        <div class="field">
            <span class="label">Body</span>
            <div class="editor-box @error('body') is-invalid @enderror">
                <div id="toolbar">
                    <button type="button" class="ql-bold" title="Bold"></button>
                    <button type="button" class="ql-italic" title="Italic"></button>
                    <button type="button" class="ql-strike" title="Strikethrough"></button>
                    <button type="button" class="ql-link" title="Link"></button>
                    <button type="button" class="ql-header" value="2" title="Heading"></button>
                    <button type="button" class="ql-blockquote" title="Quote"></button>
                    <button type="button" class="ql-list" value="bullet" title="Bullet list"></button>
                    <button type="button" class="ql-list" value="ordered" title="Numbered list"></button>
                    <button type="button" id="undoBtn" title="Undo">&#8630;</button>
                    <button type="button" id="redoBtn" title="Redo">&#8631;</button>
                </div>
                <div id="editor"></div>
            </div>
            {{-- the editor HTML is copied here before the form is sent (JSON field "body") --}}
            <textarea name="body" id="body" hidden>{{ old('body', $blog['body'] ?? '') }}</textarea>
            @error('body') <p class="field-error">{{ $message }}</p> @enderror
        </div>

        <div class="form-actions">
            {{-- 8 Save button --}}
            <button type="submit" class="btn btn-dark">{{ $blog ? 'Save changes' : 'Publish blog' }}</button>
            <a href="{{ $blog ? route('blogs.show', $blog['id']) : route('blogs.index') }}" class="link-muted">Cancel</a>
        </div>
    </form>
@endsection

@push('scripts')
    <script src="https://cdn.jsdelivr.net/npm/quill@1.3.7/dist/quill.min.js"></script>
    <script>
        const quill = new Quill('#editor', {
            theme: 'snow',
            placeholder: 'Write your blog here...',
            modules: {
                toolbar: '#toolbar',
                history: {delay: 500, maxStack: 100, userOnly: true}
            }
        });

        const bodyField = document.getElementById('body');

        // Editing: show the saved formatted text in the editor
        if (bodyField.value.trim() !== '') {
            quill.clipboard.dangerouslyPasteHTML(bodyField.value);
            quill.history.clear();
        }

        document.getElementById('undoBtn').addEventListener('click', () => quill.history.undo());
        document.getElementById('redoBtn').addEventListener('click', () => quill.history.redo());

        // Put the editor HTML in the body field before sending. An empty editor sends nothing.
        document.getElementById('blogForm').addEventListener('submit', () => {
            bodyField.value = quill.getText().trim() === '' ? '' : quill.root.innerHTML;
        });
    </script>
@endpush
