# MyBlog UMS Backend

Backend for the MyBlog User and Blog Management System.

## Stack

- Spring Boot 3.3.13
- Java 17
- Maven
- MyBatis
- MySQL
- REST/JSON
- Bean Validation
- Jsoup for blog HTML sanitization

## Package structure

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

## Run

Set the database environment variables if needed:

```text
DB_URL=jdbc:mysql://localhost:3306/myblog?createDatabaseIfNotExist=true&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your_password
```

Then run:

```bash
mvn clean test
mvn spring-boot:run
```

The application initializes `schema.sql` and `data.sql` on startup. The MySQL
database user must have permission to create the `myblog` database and tables.
`mvn test` uses an isolated H2 database in MySQL compatibility mode and never
modifies your local MySQL data.

## API endpoints

### Users

- `GET /api/users?q=&status_id=&page=`
- `GET /api/users/{id}`
- `POST /api/users`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`
- `GET /api/users/options`
- `GET /api/statuses`

### Blogs

- `GET /api/blogs?q=&author_id=&category_id=&tag_id=&page=`
- `GET /api/blogs/{id}`
- `POST /api/blogs`
- `PUT /api/blogs/{id}`
- `DELETE /api/blogs/{id}`
- `GET /api/categories`
- `GET /api/tags`

### Comments

- `GET /api/blogs/{id}/comments`
- `POST /api/blogs/{id}/comments`
- `DELETE /api/comments/{id}`

### Trash

- `GET /api/trash/users`
- `GET /api/trash/blogs`
- `POST /api/trash/users/{id}/restore`
- `POST /api/trash/blogs/{id}/restore`
- `DELETE /api/trash/users/{id}`
- `DELETE /api/trash/blogs/{id}`

Paginated responses use this structure:

```json
{
  "items": [],
  "currentPage": 1,
  "totalPages": 0,
  "totalItems": 0
}
```

Validation errors return HTTP `400`, duplicate email returns `409`, missing
records return `404`, creates return `201`, and deletes return `204`.
