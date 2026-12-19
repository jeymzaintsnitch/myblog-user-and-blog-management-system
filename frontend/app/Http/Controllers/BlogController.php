<?php

namespace App\Http\Controllers;

use App\Services\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\View\View;

class BlogController extends Controller
{
    public function __construct(private MyBlogApi $api)
    {
    }

    // GET /blogs  (2.3 Blogs list)
    public function index(Request $request): View|RedirectResponse
    {
        $page = max(1, (int) $request->query('page', 1));

        $blogs = $this->api->get('/blogs', [
            'q' => $request->query('q'),
            'author_id' => $request->query('author_id'),
            'category_id' => $request->query('category_id'),
            'tag_id' => $request->query('tag_id'),
            'page' => $page,
        ]);

        if ($blogs['totalPages'] > 0 && $page > $blogs['totalPages']) {
            return redirect()->route('blogs.index', array_merge(
                $request->query(),
                ['page' => $blogs['totalPages']]
            ));
        }

        // The name of the tag we are filtering by, shown as a small chip.
        $activeTag = null;
        if ($request->filled('tag_id')) {
            foreach ($this->api->get('/tags') as $tag) {
                if ((string) $tag['id'] === (string) $request->query('tag_id')) {
                    $activeTag = $tag;
                }
            }
        }

        return view('blogs.index', [
            'blogs' => $blogs,
            'authors' => $this->api->get('/users/options'),
            'categories' => $this->api->get('/categories'),
            'activeTag' => $activeTag,
        ]);
    }

    // GET /blogs/new  (2.4 Create blog)
    public function create(): View
    {
        return view('blogs.form', $this->formData(null));
    }

    // POST /blogs
    public function store(Request $request): RedirectResponse
    {
        $blog = $this->api->post('/blogs', $this->payload($request));

        return redirect()->route('blogs.show', $blog['id'])->with('success', 'Blog published');
    }

    // GET /blogs/{id}  (2.5 Blog detail and comments)
    public function show(int $id): View
    {
        return view('blogs.show', [
            'blog' => $this->api->get("/blogs/{$id}"),
            'comments' => $this->api->get("/blogs/{$id}/comments"),
            'users' => $this->api->get('/users/options'),
        ]);
    }

    // GET /blogs/{id}/edit  (2.4 Edit blog)
    public function edit(int $id): View
    {
        return view('blogs.form', $this->formData($this->api->get("/blogs/{$id}")));
    }

    // PUT /blogs/{id}
    public function update(Request $request, int $id): RedirectResponse
    {
        $this->api->put("/blogs/{$id}", $this->payload($request));

        return redirect()->route('blogs.show', $id)->with('success', 'Blog updated');
    }

    // DELETE /blogs/{id}  (moves the blog to Trash)
    public function destroy(int $id): RedirectResponse
    {
        $this->api->delete("/blogs/{$id}");

        return redirect()->route('blogs.index')->with('success', 'Blog moved to trash');
    }

    private function formData(?array $blog): array
    {
        return [
            'blog' => $blog,
            'authors' => $this->api->get('/users/options'),
            'categories' => $this->api->get('/categories'),
            'tags' => $this->api->get('/tags'),
        ];
    }

    private function payload(Request $request): array
    {
        return [
            'userId' => $request->filled('userId') ? (int) $request->input('userId') : null,
            'categoryId' => $request->filled('categoryId') ? (int) $request->input('categoryId') : null,
            'title' => $request->input('title'),
            'description' => $request->input('description'),
            'body' => $request->input('body'),
            'tagIds' => array_map('intval', $request->input('tagIds', [])),
        ];
    }
}
