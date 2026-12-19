@extends('layouts.app')

@section('title', 'Back end offline')

@section('content')
    <h1 class="page-title">Cannot reach the Spring Boot back end</h1>
    <p class="muted">The front end could not connect to <code>{{ config('services.myblog.url') }}</code>.</p>
    <ol class="muted">
        <li>Start the Spring Boot app (MyBlogApplication) and wait for it to finish starting.</li>
        <li>Make sure MySQL is running.</li>
        <li>Check <code>MYBLOG_API_URL</code> in the <code>.env</code> file, then reload this page.</li>
    </ol>
@endsection
