@extends('layouts.app')

@section('title', $user ? 'Edit user' : 'Add user')

@section('content')
    {{-- The title and the button change with the mode --}}
    <h1 class="page-title">{{ $user ? 'Edit user' : 'Add user' }}</h1>

    <form method="POST" action="{{ $user ? route('users.update', $user['id']) : route('users.store') }}" class="card form">
        @csrf
        @if ($user)
            @method('PUT')
        @endif

        {{-- 1 Name field --}}
        <div class="field">
            <label for="name">Name</label>
            <input id="name" type="text" name="name" maxlength="255" value="{{ old('name', $user['name'] ?? '') }}" class="@error('name') is-invalid @enderror">
            @error('name') <p class="field-error">{{ $message }}</p> @enderror
        </div>

        {{-- 2 Email field, 3 Error message --}}
        <div class="field">
            <label for="email">Email</label>
            <input id="email" type="text" name="email" maxlength="255" value="{{ old('email', $user['email'] ?? '') }}" class="@error('email') is-invalid @enderror">
            @error('email') <p class="field-error">{{ $message }}</p> @enderror
        </div>

        {{-- 4 Status drop-down (optional) --}}
        <div class="field">
            <label for="statusId">Status</label>
            <select id="statusId" name="statusId">
                <option value="">No status</option>
                @foreach ($statuses as $status)
                    <option value="{{ $status['id'] }}" @selected((string) old('statusId', $user['status']['id'] ?? '') === (string) $status['id'])>{{ $status['name'] }}</option>
                @endforeach
            </select>
            @error('statusId') <p class="field-error">{{ $message }}</p> @enderror
        </div>

        <div class="form-actions">
            {{-- 5 Save button, 6 Cancel link --}}
            <button type="submit" class="btn btn-dark">{{ $user ? 'Save changes' : 'Save user' }}</button>
            <a href="{{ route('users.index') }}" class="link-muted">Cancel</a>
        </div>
    </form>
@endsection
