<?php

namespace App\Http\Controllers;

use App\Services\MyBlogApi;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\View\View;

class UserController extends Controller
{
    public function __construct(private MyBlogApi $api)
    {
    }

    // GET /users  (2.1 Users list)
    public function index(Request $request): View|RedirectResponse
    {
        $page = max(1, (int) $request->query('page', 1));

        $users = $this->api->get('/users', [
            'q' => $request->query('q'),
            'status_id' => $request->query('status_id'),
            'page' => $page,
        ]);

        // A page past the end (for example after deleting the last row): go to the last page.
        if ($users['totalPages'] > 0 && $page > $users['totalPages']) {
            return redirect()->route('users.index', array_merge(
                $request->query(),
                ['page' => $users['totalPages']]
            ));
        }

        return view('users.index', [
            'users' => $users,
            'statuses' => $this->api->get('/statuses'),
        ]);
    }

    // GET /users/new  (2.2 Add user)
    public function create(): View
    {
        return view('users.form', [
            'user' => null,
            'statuses' => $this->api->get('/statuses'),
        ]);
    }

    // POST /users
    public function store(Request $request): RedirectResponse
    {
        $this->api->post('/users', $this->payload($request));

        return redirect()->route('users.index')->with('success', 'User saved');
    }

    // GET /users/{id}/edit  (2.2 Edit user)
    public function edit(int $id): View
    {
        return view('users.form', [
            'user' => $this->api->get("/users/{$id}"),
            'statuses' => $this->api->get('/statuses'),
        ]);
    }

    // PUT /users/{id}
    public function update(Request $request, int $id): RedirectResponse
    {
        $this->api->put("/users/{$id}", $this->payload($request));

        return redirect()->route('users.index')->with('success', 'User updated');
    }

    // DELETE /users/{id}  (moves the user to Trash)
    public function destroy(int $id): RedirectResponse
    {
        $this->api->delete("/users/{$id}");

        return back()->with('success', 'User moved to trash');
    }

    private function payload(Request $request): array
    {
        return [
            'name' => $request->input('name'),
            'email' => $request->input('email'),
            'statusId' => $request->filled('statusId') ? (int) $request->input('statusId') : null,
        ];
    }
}
