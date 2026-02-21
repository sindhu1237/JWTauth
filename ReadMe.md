# 🔐 Spring Boot JWT Authentication — Project Guide

A complete reference for how this project handles authentication, security, and the request/response lifecycle.

---

## 📌 Common Annotations

| Annotation | Purpose |
|---|---|
| `@Entity` | This class is a database table |
| `@Repository` | This class talks to the database |
| `@RestController` | This class handles HTTP requests |
| `@Bean` | Spring should manage this class |
| `@Autowired` | Spring should inject/provide this dependency |
| `@PostMapping` | Handle POST requests |
| `@GetMapping` | Handle GET requests |

> **What is a Bean?** A Bean is an object that Spring creates and manages for you.

---

## 🗄️ Common Repository Methods

| Method | Description |
|---|---|
| `.save()` | Save a user to the database |
| `.findById()` | Find a user by ID |
| `.delete()` | Delete a user |
| `.findAll()` | Get all users |
| `.findByUsername()` | Find a user by username *(custom)* |

---

## 🔄 The Request / Response Cycle

```
Browser sends request
        ↓
Spring catches it
        ↓
Looks at URL → finds matching @PostMapping / @GetMapping
        ↓
Calls that method
        ↓
Method returns response
        ↓
Spring converts response to JSON
        ↓
Sends back to browser
```

---

## 📦 Core Classes

### `User.java`
Represents a user in the database.

### `UserRepository.java`
Handles all database operations for users.

### `JwtTokenProvider.java`
Creates and validates JWT tokens.

### `JwtAuthenticationFilter.java`
Runs on **every** request to check if a JWT token is valid.

### `SecurityConfig.java`
Configures Spring Security — defines which endpoints require authentication.

### `AuthController.java`
Handles user signup and login.

### `UserController.java`
Protected endpoints — requires a valid JWT token.

---

## 🔑 How JWT Works — Step by Step

```
1. USER LOGS IN WITH PASSWORD
        ↓
2. generateToken("john") is called
   ├─ Create payload: {"sub": "john", "iat": 1234567890, "exp": 1234654290}
   ├─ Encode with Base64
   ├─ Sign with secret key using HS512
   └─ Return: "eyJhbGciOiJIUzUxMiJ9.eyJzdWI..."
        ↓
3. USER SENDS REQUEST WITH TOKEN
   Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWI...
        ↓
4. validateToken(token) is called
   ├─ Extract the signature from token
   ├─ Re-sign the header+payload with secret key
   ├─ Compare: new signature == old signature?
   │   └─ If YES → Token is valid (not modified)
   │   └─ If NO  → Token is fake (someone modified it)
   └─ Check expiration time
       └─ If expired     → return false
       └─ If not expired → return true
        ↓
5. If validateToken() returns true
   └─ getUsernameFromToken() is called
       └─ Extract "john" from token payload
       └─ Use "john" to find user in database
```

---

## 🚦 Request Flow Through JwtAuthenticationFilter

```
Request arrives: GET /api/users/me
                 Authorization: Bearer eyJhbGci...
        ↓
JwtAuthenticationFilter.doFilterInternal() runs
   ├─ Step 1: extractJwtFromRequest()
   │           └─ Extracts "eyJhbGci..." from header
   ├─ Step 2: Check if jwt exists → YES, continue
   ├─ Step 3: validateToken("eyJhbGci...")
   │           └─ Verify signature
   │           └─ Check expiration
   │           └─ Returns: true (valid)
   ├─ Step 4: getUsernameFromToken("eyJhbGci...")
   │           └─ Decodes and extracts "john"
   ├─ Step 5: Create authentication object
   │           └─ UsernamePasswordAuthenticationToken("john", null, [])
   ├─ Step 6: Set in SecurityContextHolder
   │           └─ Now Spring Security knows user is "john"
   └─ Step 7: filterChain.doFilter() → continue
        ↓
Request continues to UserController.getCurrentUserProfile()
   ├─ Get "john" from SecurityContextHolder
   ├─ Load user from database
   └─ Return user data
        ↓
Response sent back to client
```

**If the token is invalid:**
```
validateToken() returns false
        ↓
Skip authentication setup → continue to endpoint
        ↓
Endpoint checks: "Is user authenticated?"
   ├─ SecurityContextHolder has no authentication
   └─ Returns 401 Unauthorized → request blocked
```

---

## 🛡️ Security Configuration Flow

```
Incoming Request: GET /api/users/me
        ↓
Spring Security Checks:
   1. Is this a public endpoint?
      - /api/auth/login   ✓ Public
      - /api/auth/signup  ✓ Public
      - /api/public/**    ✓ Public
      - /api/users/me     ✗ NOT public → needs auth

   2. Is the user authenticated?
      └─ Check SecurityContextHolder (set by JwtAuthenticationFilter)

        ↓                          ↓
✓ Authenticated            ✗ Not Authenticated
  Grant Access               401 Unauthorized
  Continue request           Block request
```

---

## 🔒 Password Hashing

### Registration
```
User enters: "password123"
        ↓
BCrypt algorithm (one-way function)
        ↓
Stored in database: "$2a$10$9BXX3CppX5..."
```

### Login
```
User enters: "password123"
        ↓
Get stored hash from database: "$2a$10$9BXX3CppX5..."
        ↓
BCrypt("password123") == "$2a$10$9BXX3CppX5..."?
   ✓ Match    → Login successful
   ✗ No match → Login failed
```

> **Why is this secure?** You cannot "decrypt" a BCrypt hash. Even if the database is compromised, the hashes are useless — an attacker cannot reverse them to obtain original passwords.

---

## 🔁 Complete Login Flow

```
1. Browser sends:
   POST /api/auth/login
   { "username": "john", "password": "password123" }
        ↓
2. Spring Security: Is /api/auth/login public? YES → allow
        ↓
3. AuthController.login() called
   └─ Spring converts JSON → LoginRequest object
        ↓
4. userRepository.findByUsername("john")
   └─ Found: User(id=1, username="john", password="$2a$10$...", ...)
        ↓
5. passwordEncoder.matches("password123", "$2a$10$...")
   └─ Result: true ✓
        ↓
6. jwtTokenProvider.generateToken("john")
   └─ Token contains:
      Header:  { "alg": "HS512", "typ": "JWT" }
      Payload: { "sub": "john", "iat": 1624000000, "exp": 1624086400 }
        ↓
7. Response returned:
   {
     "token":    "eyJhbGciOiJIUzUxMiJ9...",
     "username": "john",
     "email":    "john@example.com",
     "role":     "ROLE_USER",
     "message":  "Login successful"
   }
        ↓
8. Client stores token:
   localStorage.setItem("token", "eyJhbGciOiJIUzUxMiJ9...")
```

---

## 🔁 Complete Protected Request Flow

```
1. Browser sends:
   GET /api/users/me
   Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
        ↓
2. JwtAuthenticationFilter extracts token
        ↓
3. validateToken(jwt)
   ✓ Signature correct
   ✓ Not expired
   └─ Result: true
        ↓
4. getUsernameFromToken(jwt) → "john"
        ↓
5. SecurityContextHolder.setAuthentication("john")
        ↓
6. UserController.getCurrentUserProfile()
   └─ Gets "john" from SecurityContextHolder
        ↓
7. userRepository.findByUsername("john")
   └─ Found: User(id=1, username="john", ...)
        ↓
8. Response:
   {
     "id":       1,
     "username": "john",
     "email":    "john@example.com",
     "role":     "ROLE_USER",
     "active":   true
   }
```

### Protected Endpoint Scenarios

| Scenario | Filter Result | Response |
|---|---|---|
| Valid JWT sent | ✓ Token valid → SecurityContext set | `200 OK` |
| No token sent | ✗ Missing → SecurityContext empty | `401 Unauthorized` |
| Invalid token | ✗ Fails validation → SecurityContext empty | `401 Unauthorized` |

---

## 🎢 Real-World Analogy — Theme Park

### ❌ Without JWT (Session-based)

```
Check-in:  Staff writes your info on a clipboard → gives you a wristband number
At rides:  Staff looks up wristband number on the clipboard

PROBLEM: Clipboard must be carried everywhere.
         If clipboard is lost, everyone is blocked.
         Server must store all sessions in memory.
```

### ✅ With JWT (Token-based)

```
Check-in:  Staff creates a special wristband
           (contains your name + expiry time + staff signature — encrypted)

At rides:  Staff checks wristband directly
           Is the signature valid? Is it expired?
           No clipboard lookup needed!

ADVANTAGE: No central state required. Works across different parks (CORS).
```

### How the Analogy Maps to This Project

| Theme Park | This Project |
|---|---|
| ID card | Username + Password |
| Staff verifies ID | `AuthController` validates credentials |
| Creates wristband | `jwtTokenProvider.generateToken()` |
| Wear wristband | Return JWT token to client |
| Show wristband at rides | Send JWT in `Authorization` header |
| Check signature | `JwtAuthenticationFilter.validateToken()` |
| Check expiry | Token expiration check |
| Read name from wristband | `getUsernameFromToken()` |
| Grant ride access | Set `SecurityContextHolder` |

---

## ⚖️ Stateful vs Stateless Authentication

### Stateful (Session-based)
```
Server stores: Session ID → User info
               "abc123"   → { username: "john", role: "admin" }

Client sends:  "abc123"
Server:        Looks up session → finds user info
               (Requires server-side memory)
```

### Stateless (JWT)
```
Server stores: Nothing in memory

Client sends:  JWT token (self-contained — includes user info)
Server:        Verifies signature → extracts user info
               (No database or memory lookup required)
```