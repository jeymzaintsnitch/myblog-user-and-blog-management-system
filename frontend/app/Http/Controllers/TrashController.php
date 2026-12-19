<?php

namespace App\Http\Controllers;

use App\Services\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\View\View;

class TrashController extends Controller
{
    public function __construct(private MyBlogApi $api)
    {
    }

    // GET /trash  (2.7 Trash)
    public function index(): View
    {
        return view('trash.index', [
            'users' => $this->api->get('/trash/users'),
            'blogs' => $this->api->get('/trash/blogs'),
        ]);
    }

    public function restoreUser(int $id): RedirectResponse
    {
        $this->api->post("/trash/users/{$id}/restore");

        return back()->with('success', 'User restored');
    }

    public function restoreBlog(int $id): RedirectResponse
    {
        $this->api->post("/trash/blogs/{$id}/restore");

        return back()->with('success', 'Blog restored');
    }

    public function destroyUser(int $id): RedirectResponse
    {
        $this->api->delete("/trash/users/{$id}");

        return back()->with('success', 'User deleted forever');
    }

    public function destroyBlog(int $id): RedirectResponse
    {
        $this->api->delete("/trash/blogs/{$id}");

        return back()->with('success', 'Blog deleted forever');
    }
}
