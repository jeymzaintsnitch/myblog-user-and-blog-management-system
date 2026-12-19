# MyBlog front end (Laravel + Blade)

Front end for the MyBlog SRS v2.0. It only shows screens and calls the Spring Boot REST API
(`http://localhost:8080/api`). The database is on the Spring Boot side, so Laravel needs no database.

## Run it

1. Start MySQL, then run the Spring Boot back end (`MyBlogApplication`) on port 8080.
2. In this folder:

```powershell
composer install
copy .env.example .env
php artisan key:generate
php artisan serve
```

3. Open http://localhost:8000

The API address is `MYBLOG_API_URL` in `.env` (default `http://localhost:8080/api`).
If the page says it cannot reach the back end, Spring Boot is not running.

## Flow

Browser > Laravel route (routes/web.php) > Controller > `MyBlogApi` service > Spring Boot Controller > Service > Mapper > MySQL
and the JSON comes back to the Blade view.

## Where each SRS screen lives

| SRS | Route | Controller | View |
|---|---|---|---|
| 2.1 Users list | /users | UserController@index | resources/views/users/index.blade.php |
| 2.2 Add / edit user | /users/new, /users/{id}/edit | UserController | resources/views/users/form.blade.php |
| 2.3 Blogs list | /blogs | BlogController@index | resources/views/blogs/index.blade.php |
| 2.4 Create / edit blog | /blogs/new, /blogs/{id}/edit | BlogController | resources/views/blogs/form.blade.php (Quill editor) |
| 2.5 Blog detail + comments | /blogs/{id} | BlogController@show, CommentController | resources/views/blogs/show.blade.php |
| 2.6 Delete dialog | any delete button | n/a | resources/views/partials/confirm-modal.blade.php + public/js/myblog.js |
| 2.7 Trash | /trash | TrashController | resources/views/trash/index.blade.php |

Reusable parts: `components/status-badge.blade.php` (status badge), `partials/confirm-modal.blade.php` (delete dialog),
`partials/pager.blade.php` (page links that keep search and filters).

All API calls go through `app/Services/MyBlogApi.php`. A 400 or 409 from the API sends the user back to the form with
the typed values and the message under the failing field (`app/Exceptions/ApiValidationException.php`). A 404 shows the not-found page.

The blog editor loads Quill 1.3.7 from the jsDelivr CDN, so the computer needs internet access for that page.
