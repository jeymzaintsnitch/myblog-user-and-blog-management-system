# MyBlog: User and Blog Management System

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

## Code structure

```text
myblog-user-and-blog-management-system/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/taguig/pup/
│   │   │   ├── MyBlogApplication.java
│   │   │   ├── config/WebConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── BlogController.java
│   │   │   │   ├── CommentController.java
│   │   │   │   ├── LookupController.java
│   │   │   │   ├── TrashController.java
│   │   │   │   └── UserController.java
│   │   │   ├── dto/
│   │   │   │   ├── common/PageResponse.java
│   │   │   │   ├── request/
│   │   │   │   │   ├── BlogRequest.java
│   │   │   │   │   ├── CommentRequest.java
│   │   │   │   │   └── UserRequest.java
│   │   │   │   └── response/
│   │   │   │       ├── BlogResponse.java
│   │   │   │       ├── CommentResponse.java
│   │   │   │       ├── ErrorResponse.java
│   │   │   │       ├── TrashBlogResponse.java
│   │   │   │       ├── TrashUserResponse.java
│   │   │   │       ├── UserResponse.java
│   │   │   │       └── ...
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateEmailException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidReferenceException.java
│   │   │   │   └── NotFoundException.java
│   │   │   ├── mapper/
│   │   │   │   ├── BlogMapper.java
│   │   │   │   ├── CategoryMapper.java
│   │   │   │   ├── CommentMapper.java
│   │   │   │   ├── StatusMapper.java
│   │   │   │   ├── TagMapper.java
│   │   │   │   └── UserMapper.java
│   │   │   ├── model/
│   │   │   │   ├── BlogDetailRow.java
│   │   │   │   ├── BlogListRow.java
│   │   │   │   ├── BlogWriteModel.java
│   │   │   │   ├── CommentRow.java
│   │   │   │   ├── CommentWriteModel.java
│   │   │   │   ├── UserListRow.java
│   │   │   │   ├── UserRow.java
│   │   │   │   └── UserWriteModel.java
│   │   │   └── service/
│   │   │       ├── BlogService.java
│   │   │       ├── CommentService.java
│   │   │       ├── TrashService.java
│   │   │       ├── UserService.java
│   │   │       └── impl/
│   │   │           ├── BlogServiceImpl.java
│   │   │           ├── CommentServiceImpl.java
│   │   │           ├── TrashServiceImpl.java
│   │   │           └── UserServiceImpl.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── data.sql
│   │       ├── schema.sql
│   │       └── mapper/
│   │           ├── BlogMapper.xml
│   │           ├── CategoryMapper.xml
│   │           ├── CommentMapper.xml
│   │           ├── StatusMapper.xml
│   │           ├── TagMapper.xml
│   │           └── UserMapper.xml
│   └── test/java/com/taguig/pup/
│       └── ApiIntegrationTest.java
└── .gitignore
```

Request flow:

```text
Frontend/Postman
        ↓
Controller
        ↓
Service interface → ServiceImpl
        ↓
Mapper interface → Mapper.xml
        ↓
MySQL database
```

## Backend setup

### 1. Install prerequisites

- Java 17
- MySQL Server 8 or later
- Git
- Eclipse with Maven support

Check Java and Git:

```powershell
java -version
git --version
```

### 2. Clone the project

Open PowerShell and go to your Eclipse workspace:

```powershell
cd "C:\Users\YourName\eclipse-workspace"
git clone https://github.com/jeymzaintsnitch/myblog-user-and-blog-management-system.git
```

### 3. Import into Eclipse

1. Open Eclipse.
2. Select **File → Import**.
3. Select **Maven → Existing Maven Projects**.
4. Select the cloned `myblog-user-and-blog-management-system` folder.
5. Select `pom.xml`.
6. Click **Finish**.
7. Right-click the project → **Maven → Update Project**.

### 4. Configure MySQL

Start MySQL Server. Set these environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/myblog?createDatabaseIfNotExist=true&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

Or update `src/main/resources/application.properties` locally:

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

The application creates the `myblog` database tables and sample lookup data
from `schema.sql` and `data.sql` on startup.

### 5. Run the backend in Eclipse

1. Open `src/main/java/com/taguig/pup/MyBlogApplication.java`.
2. Right-click the file.
3. Select **Run As → Spring Boot App**.

Backend URL:

```text
http://localhost:8080
```

### 6. Run tests

From the project folder:

```powershell
mvn test
```

Tests use an isolated H2 database in MySQL compatibility mode. They do not
modify local MySQL data.

### 7. Check the API

Open this URL in Postman or a browser:

```text
GET http://localhost:8080/api/statuses
```

Expected result: `200 OK` with `Active` and `Inactive` statuses.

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
