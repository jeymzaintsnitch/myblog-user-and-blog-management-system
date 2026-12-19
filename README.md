# MyBlog: User and Blog Management System

A full-stack web application for managing users, blogs, comments, categories, tags, and Trash through a frontend interface and Spring Boot REST API.

## Stack

- Spring Boot 3.3.13
- Java 17
- Maven
- MyBatis
- MySQL
- Bean Validation
- Jsoup HTML sanitization

---

## Backend setup in Eclipse

1. Install Java 17, MySQL, Git, and Eclipse with Maven support.
2. Clone the project:

```powershell
git clone https://github.com/jeymzaintsnitch/myblog-user-and-blog-management-system.git
```

3. In Eclipse, select **File → Import**.
4. Select **Maven → Existing Maven Projects**.
5. Select the cloned project folder and `pom.xml`.
6. Click **Finish**.
7. Right-click project → **Maven → Update Project**.
8. Start MySQL and configure the password in `application.properties`.
9. Run `MyBlogApplication.java` as **Spring Boot App**.

The application initializes the database using `schema.sql` and `data.sql`.

Backend URL:

```text
http://localhost:8080
```

---

## Code structure

```text
Controller → Service → Mapper → MySQL
               ↓
              DTO
```

```text
com.taguig.pup
├── config
├── controller
├── dto
│   ├── common
│   ├── request
│   └── response
├── exception
├── mapper
├── model
└── service
    └── impl
```

MyBatis SQL files are in:

```text
src/main/resources/mapper/*.xml
```

No repository layer is used. MyBatis `Mapper` is the database access layer.

---

## API groups

- Users: `/api/users`, `/api/statuses`
- Blogs: `/api/blogs`, `/api/categories`, `/api/tags`
- Comments: `/api/blogs/{id}/comments`, `/api/comments/{id}`
- Trash: `/api/trash/users`, `/api/trash/blogs`

Every feature is available through REST JSON and testable in Postman.
See [`API.md`](API.md) for endpoint details and frontend request/response examples.

---

## Important requirements

- Users: 10 records per page.
- Blogs: 9 records per page, newest first.
- Pagination starts at `page=1`.
- Filtering and pagination happen in SQL.
- Normal lists exclude soft-deleted records.
- Deleted user email remains reserved until permanent deletion.
- Blog tags are replaced on every blog update.
- Blog HTML is cleaned before saving and returning.
- User permanent deletion removes related blogs and comments.
- Blog permanent deletion removes comments and tag links.

HTTP responses:

| Status | Meaning |
|---:|---|
| `200` | Read, update, or restore succeeded |
| `201` | Create succeeded |
| `204` | Delete succeeded |
| `400` | Validation or invalid reference |
| `404` | Record not found |
| `409` | Duplicate email or data conflict |

---

## Testing

Run from the project folder:

```powershell
mvn test
```

Tests use an isolated H2 database in MySQL compatibility mode. Production still
uses MySQL.
