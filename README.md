# Academic ERP – 4.1 Department CRUD

Create, read, update and delete departments (Admin, Accounts, …) with a capacity.
Selecting a department shows all its employees.

Stack: Spring Boot 3 (Java 17) + MySQL + plain HTML/JS front-end + Google OAuth with RBAC.

## Roles
| Role | Who | Can do |
|---|---|---|
| Admin | Google accounts listed in `ADMIN_EMAILS` | Create / edit / delete departments, view employees |
| Normal User | Any other Google account | View departments and their employees only |

## 1. Database
```bash
mysql -u root -p < db/create_department.sql
mysql -u root -p < db/alter_department.sql
mysql -u root -p < db/insert_department.sql
```
Employees are hardcoded in `insert_department.sql` (employee management is use case 4.2).

## 2. Google OAuth credentials
console.cloud.google.com → APIs & Services → Credentials → Create OAuth client ID (Web application).
Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`

## 3. Run
```bash
export DB_USERNAME=root DB_PASSWORD=yourpassword
export GOOGLE_CLIENT_ID=xxx GOOGLE_CLIENT_SECRET=yyy
export ADMIN_EMAILS=your.admin@gmail.com
mvn spring-boot:run
```
The database design PDF (Deliverable 2) is in `docs/`.

Or simply `./run.sh` — it reads the client ID/secret from the `client_secret_*.json` in ~/Downloads
and asks for the MySQL password and admin email.

Open http://localhost:8080, log in with the admin account, then log out and log in with a second (normal) account.

## 4. Tests (normal + exception flows)
`mvn test` runs `DepartmentApiTest` against the configured database (sample data must be loaded).

## Error handling (no 500s for expected errors)
| Case | HTTP |
|---|---|
| Empty name, capacity < 1, non-number capacity | 400 |
| Department id not found | 404 |
| Duplicate department name | 409 |
| Capacity reduced below current employee count | 409 |
| Delete a department that still has employees | 409 |
| Normal User tries create/edit/delete | 403 |
| Not logged in (API) | 401 |

## Where to change things
| Change | File |
|---|---|
| Table / columns | `db/*.sql`, `entity/Department.java`, `dto/DepartmentRequest.java`, `dto/DepartmentResponse.java` |
| Business rules | `service/DepartmentService.java` |
| REST endpoints | `controller/DepartmentController.java` |
| Validation messages | `dto/DepartmentRequest.java`, `exception/GlobalExceptionHandler.java` |
| Roles / who is admin | `config/SecurityConfig.java`, `application.properties` (`app.admin-emails`) |
| UI | `src/main/resources/static/index.html`, `app.js`, `style.css` |
