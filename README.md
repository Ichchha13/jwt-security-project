# Experiment 7: Spring Security with JWT Authentication & RBAC

## How to Run

1. Open this folder in VS Code
2. Open Terminal: `Ctrl + backtick`
3. Run: `mvn spring-boot:run`
4. Wait for "DATABASE SEEDED" message in terminal
5. Server runs at http://localhost:8080

## Pre-loaded Test Accounts

| Username  | Password  | Roles                      |
|-----------|-----------|----------------------------|
| admin     | admin123  | ROLE_ADMIN, ROLE_USER      |
| user      | user123   | ROLE_USER                  |
| moderator | mod123    | ROLE_MODERATOR, ROLE_USER  |

---

## Testing with curl (copy-paste these commands)

### Part (a): Login and get JWT Token

```bash
# Login as admin
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Login as normal user
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'

# Login as moderator
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"moderator","password":"mod123"}'

# Register a new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser","password":"newpass123","email":"newuser@example.com"}'
```

Copy the "token" value from the login response. Use it in the commands below replacing YOUR_TOKEN_HERE.

### Part (b): Public vs Protected Endpoints

```bash
# PUBLIC - works without any token
curl http://localhost:8080/api/public/hello
curl http://localhost:8080/api/public/status

# PROTECTED - fails without token (returns 403)
curl http://localhost:8080/api/user/profile

# PROTECTED - works with valid token
curl http://localhost:8080/api/user/profile \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Part (c): Role-Based Access Control (RBAC)

```bash
# ADMIN endpoints - only works with admin token
curl http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer ADMIN_TOKEN_HERE"

curl http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer ADMIN_TOKEN_HERE"

# ADMIN endpoint with USER token - returns 403 Forbidden
curl http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer USER_TOKEN_HERE"

# MODERATOR endpoints - works with moderator OR admin token
curl http://localhost:8080/api/moderator/dashboard \
  -H "Authorization: Bearer MODERATOR_TOKEN_HERE"

curl http://localhost:8080/api/moderator/reports \
  -H "Authorization: Bearer ADMIN_TOKEN_HERE"

# MODERATOR endpoint with USER token - returns 403 Forbidden
curl http://localhost:8080/api/moderator/dashboard \
  -H "Authorization: Bearer USER_TOKEN_HERE"
```

---

## Quick Test Script (run after starting server)

Save this as test.sh and run with `bash test.sh`:

```bash
#!/bin/bash
echo "=== Login as admin ==="
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "Admin token: ${ADMIN_TOKEN:0:50}..."

echo ""
echo "=== Login as user ==="
USER_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
echo "User token: ${USER_TOKEN:0:50}..."

echo ""
echo "=== Public endpoint (no token) ==="
curl -s http://localhost:8080/api/public/hello | python3 -m json.tool

echo ""
echo "=== User profile with admin token ==="
curl -s http://localhost:8080/api/user/profile -H "Authorization: Bearer $ADMIN_TOKEN" | python3 -m json.tool

echo ""
echo "=== Admin dashboard with admin token ==="
curl -s http://localhost:8080/api/admin/dashboard -H "Authorization: Bearer $ADMIN_TOKEN" | python3 -m json.tool

echo ""
echo "=== Admin dashboard with user token (should fail 403) ==="
curl -s -w "\nHTTP Status: %{http_code}\n" http://localhost:8080/api/admin/dashboard -H "Authorization: Bearer $USER_TOKEN"

echo ""
echo "=== Protected endpoint without token (should fail 403) ==="
curl -s -w "\nHTTP Status: %{http_code}\n" http://localhost:8080/api/user/profile
```

---

## Project Structure

```
src/main/java/com/experiment7/
├── JwtSecurityApplication.java          # Main class
├── config/
│   ├── SecurityConfig.java              # Part (b)(c): Security rules, filters, RBAC
│   └── DataLoader.java                  # Seeds test users and roles
├── controller/
│   ├── AuthController.java              # Part (a): /login and /register
│   └── TestController.java              # Part (b)(c): public/protected/admin/mod endpoints
├── dto/
│   └── AuthDtos.java                    # Request/Response DTOs
├── entity/
│   ├── User.java                        # User entity with roles
│   └── Role.java                        # Role entity
├── filter/
│   └── JwtAuthenticationFilter.java     # Part (b): JWT validation filter
├── repository/
│   ├── UserRepository.java
│   └── RoleRepository.java
├── service/
│   └── CustomUserDetailsService.java    # Loads user from DB
└── util/
    └── JwtUtil.java                     # Part (a): JWT generate/validate
```

## Part Mapping

| Part | What | Key Files |
|------|------|-----------|
| (a) | Login endpoint + JWT token generation | AuthController.java, JwtUtil.java |
| (b) | JWT filter + public/protected routes | JwtAuthenticationFilter.java, SecurityConfig.java |
| (c) | RBAC with @PreAuthorize + role-based endpoints | SecurityConfig.java, TestController.java |
