# MyBlog API Contract

Frontend reference for the MyBlog backend.

## Base URL

```text
http://localhost:8080/api
```

Use JSON for request bodies:

```http
Content-Type: application/json
```

No authentication is required for this activity.

---

## HTTP status codes

| Status | Meaning |
|---:|---|
| `200` | Read, update, or restore succeeded |
| `201` | Create succeeded |
| `204` | Delete succeeded; response has no body |
| `400` | Validation or invalid reference |
| `404` | Record not found |
| `409` | Duplicate email or data conflict |

Error response:

```json
{
  "message": "Validation failed",
  "errors": {
    "email": "Email must be valid"
  }
}
```

---

## Common response structures

### Paginated response

Used by users and blogs.

```json
{
  "items": [],
  "currentPage": 1,
  "totalPages": 1,
  "totalItems": 0
}
```

### User summary

```json
{
  "id": 1,
  "name": "Ana Reyes"
}
```

---

## Users

### List users

```http
GET /api/users?q=ana&status_id=1&page=1
```

All query parameters are optional. Search matches name or email.

Response item:

```json
{
  "id": 1,
  "name": "Ana Reyes",
  "email": "ana@example.com",
  "status": {
    "id": 1,
    "name": "Active"
  },
  "blogCount": 2,
  "createdAt": "2026-12-20T10:00:00"
}
```

### Get user

```http
GET /api/users/{id}
```

### Create user

```http
POST /api/users
```

```json
{
  "name": "Ana Reyes",
  "email": "ana@example.com",
  "statusId": 1
}
```

`statusId` is optional.

### Update user

```http
PUT /api/users/{id}
```

Uses the same JSON body as create.

### Move user to Trash

```http
DELETE /api/users/{id}
```

### User options

Returns active users only.

```http
GET /api/users/options
```

### Statuses

```http
GET /api/statuses
```

---

## Blogs

### List blogs

```http
GET /api/blogs?q=java&author_id=1&category_id=2&tag_id=3&page=1
```

All query parameters are optional. Results are newest first.

Response item:

```json
{
  "id": 1,
  "title": "My First Blog",
  "description": "Short description",
  "author": {
    "id": 1,
    "name": "Ana Reyes"
  },
  "category": {
    "id": 2,
    "name": "Tutorial"
  },
  "createdAt": "2026-12-20T10:00:00"
}
```

`category` is `null` when the blog has no category.

### Get blog details

```http
GET /api/blogs/{id}
```

Response also includes `body` and `tags`:

```json
{
  "id": 1,
  "title": "My First Blog",
  "description": "Short description",
  "body": "<p>Clean blog content.</p>",
  "author": {
    "id": 1,
    "name": "Ana Reyes"
  },
  "category": null,
  "tags": [
    {
      "id": 1,
      "name": "tutorial"
    }
  ],
  "createdAt": "2026-12-20T10:00:00"
}
```

### Create blog

```http
POST /api/blogs
```

```json
{
  "userId": 1,
  "categoryId": 2,
  "title": "My First Blog",
  "description": "Short description",
  "body": "<p>Blog content from the editor.</p>",
  "tagIds": [1, 3]
}
```

`categoryId` and `tagIds` are optional. The server cleans the HTML body.

### Update blog

```http
PUT /api/blogs/{id}
```

Uses the same JSON body as create. The submitted `tagIds` replace existing tags.

### Move blog to Trash

```http
DELETE /api/blogs/{id}
```

### Categories

```http
GET /api/categories
```

### Tags

```http
GET /api/tags
```

---

## Comments

### List comments

Returns newest comments first.

```http
GET /api/blogs/{blogId}/comments
```

Response:

```json
[
  {
    "id": 1,
    "blogId": 1,
    "commenter": {
      "id": 2,
      "name": "Ben Cruz"
    },
    "body": "Good blog.",
    "createdAt": "2026-12-20T10:30:00"
  }
]
```

### Add comment

```http
POST /api/blogs/{blogId}/comments
```

```json
{
  "userId": 2,
  "body": "Good blog."
}
```

### Permanently delete comment

```http
DELETE /api/comments/{id}
```

---

## Trash

### List deleted users

```http
GET /api/trash/users
```

### List deleted blogs

```http
GET /api/trash/blogs
```

### Restore user

```http
POST /api/trash/users/{id}/restore
```

### Restore blog

```http
POST /api/trash/blogs/{id}/restore
```

### Permanently delete user

```http
DELETE /api/trash/users/{id}
```

Removes the user, their blogs, and related comments.

### Permanently delete blog

```http
DELETE /api/trash/blogs/{id}
```

Removes the blog, comments, and tag links.
