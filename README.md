# Spring Boot ACL — Domain & Object Level

**Stack:** Spring Boot 3.3.x, Spring Security ACL, H2, JPA

## Run

```bash
mvn spring-boot:run
```

Users (HTTP Basic):
- `alice` / `password`
- `bob` / `password`
- `admin` / `password` (ROLE_ADMIN)

## API

Create (owner gets READ/WRITE/ADMIN on that document):
```bash
curl -u alice:password -H "Content-Type: application/json" -d '{"title":"Doc A","content":"hello","domainKey":"FINANCE"}' http://localhost:8080/api/documents
```

List (post-filtered by READ permission):
```bash
curl -u alice:password http://localhost:8080/api/documents
```

Get by id:
```bash
curl -u alice:password http://localhost:8080/api/documents/1
```

Update (requires WRITE on object):
```bash
curl -u alice:password -X PUT -H "Content-Type: application/json" -d '{"title":"Doc A2","content":"updated"}' http://localhost:8080/api/documents/1
```

Grant permission (ROLE_ADMIN or ADMINISTRATION on object):
```bash
curl -u alice:password -X POST -H "Content-Type: application/json" -d '{"username":"bob","permission":"READ"}' http://localhost:8080/api/documents/1/acl/grant
# or as global admin
curl -u admin:password -X POST -H "Content-Type: application/json" -d '{"username":"bob","permission":"WRITE"}' http://localhost:8080/api/documents/1/acl/grant
```

## Notes

- Domain-level is represented by `domainKey` (e.g. PUBLIC/FINANCE). You can extend rules to auto-grant based on domain.
- Object-level permissions are enforced via `hasPermission(..)` and ACL tables.
