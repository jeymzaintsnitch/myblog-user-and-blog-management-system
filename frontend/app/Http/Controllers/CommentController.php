<?php

namespace App\Http\Controllers;

use App\Services\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;

class CommentController extends Controller
{
    public function __construct(private MyBlogApi $api)
    {
    }

    // POST /blogs/{id}/comments
    public function store(Request $request, int $id): RedirectResponse
    {
        $this->api->post("/blogs/{$id}/comments", [
            'userId' => $request->filled('userId') ? (int) $request->input('userId') : null,
            'body' => $request->input('body'),
        ]);

        return redirect()->route('blogs.show', $id)->with('success', 'Comment posted');
    }

    // DELETE /comments/{id}  (permanent)
    public function destroy(int $id): RedirectResponse
    {
        $this->api->delete("/comments/{$id}");

        return back()->with('success', 'Comment deleted');
    }
}
