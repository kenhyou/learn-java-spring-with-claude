# Lesson 10 — Security Basics

## Goal

Lock down the API with **Spring Security**. You'll see the default protection it adds, then configure your own rules: public vs. authenticated endpoints, in-memory users with roles, HTTP Basic auth, and password hashing. We finish with a conceptual overview of **JWT** for stateless APIs.

---

## Concept

### What Spring Security gives you

Add the dependency and *every* endpoint is protected by default — that's the "secure by default" philosophy. You then **opt-in** to what's public. Spring Security works as a **filter chain** in front of your controllers: it authenticates the request (who are you?) and authorizes it (are you allowed?).

Core pieces:

- **`SecurityFilterChain`** — a bean where you declare which paths are public, which need authentication, and which need specific roles.
- **`UserDetailsService`** — supplies users (from memory, a DB, etc.).
- **`PasswordEncoder`** — hashes passwords (never store plaintext). **BCrypt** is the standard choice.
- **Authentication schemes** — HTTP **Basic** (username/password per request, simple, good for learning), form login, or token-based (**JWT**).

### Authentication vs authorization

- **Authentication** — *who are you?* (verify credentials).
- **Authorization** — *what may you do?* (roles/authorities, e.g. `ROLE_ADMIN`).

### Stateless APIs & JWT (overview)

HTTP Basic re-sends credentials every request; session-based auth stores state on the server. Modern APIs often go **stateless** with **JWT** (JSON Web Tokens): the client logs in once, gets a signed token, and sends it in the `Authorization: Bearer <token>` header on each request. The server verifies the signature — no server-side session. We'll *understand* JWT here; wiring a full JWT flow is a great stretch goal.

---

## We code together

### 1. Add Spring Security

`build.gradle`:

```groovy
implementation 'org.springframework.boot:spring-boot-starter-security'
testImplementation 'org.springframework.security:spring-security-test'
```

Restart the app and `curl localhost:8080/api/tasks` — you now get **401 Unauthorized**. Security is on by default. (Spring logs a generated password for the default `user` at startup.)

### 2. Define users, roles, and a password encoder

`config/SecurityConfig.java`:

```java
package com.example.taskmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public InMemoryUserDetailsManager users(PasswordEncoder encoder) {
        UserDetails reader = User.withUsername("reader")
                .password(encoder.encode("reader-pass")).roles("USER").build();
        UserDetails admin = User.withUsername("admin")
                .password(encoder.encode("admin-pass")).roles("USER", "ADMIN").build();
        return new InMemoryUserDetailsManager(reader, admin);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/h2-console/**").permitAll()        // public
                .requestMatchers(HttpMethod.GET, "/api/tasks/**").hasRole("USER")
                .requestMatchers(HttpMethod.DELETE, "/api/tasks/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .httpBasic(basic -> {})                                        // HTTP Basic auth
            // For a JSON API we disable CSRF and the login form (stateless-ish):
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(f -> f.disable()));   // allow H2 console frames
        return http.build();
    }
}
```

This says: the health check and H2 console are public; reading tasks needs `USER`; deleting needs `ADMIN`; everything else needs authentication; credentials come via HTTP Basic.

> CSRF protection matters for browser/session apps but is typically disabled for stateless token/Basic APIs. We disable it here because our clients are API callers, not browser forms.

---

## Run & verify

```bash
./gradlew bootRun

# public — no creds needed
curl -i localhost:8080/

# no creds → 401
curl -i localhost:8080/api/tasks

# reader can GET
curl -u reader:reader-pass localhost:8080/api/tasks

# reader CANNOT delete → 403 Forbidden
curl -i -u reader:reader-pass -X DELETE localhost:8080/api/tasks/1

# admin CAN delete
curl -i -u admin:admin-pass -X DELETE localhost:8080/api/tasks/1
```

You should see 401 without credentials, 403 when a `reader` tries to delete, and success for `admin`.

---

## Your turn

1. Add a `POST /api/tasks` rule that requires `ROLE_USER`, and verify an unauthenticated POST is rejected.
2. Add a third user with only a non-existent role and confirm they're forbidden everywhere protected.
3. Update your `@WebMvcTest`/integration tests for the new security: use `spring-security-test` helpers (e.g. `with(httpBasic(...))` or `@WithMockUser`) so they still pass.
4. **Stretch:** read the JWT overview and sketch (in comments or notes) how you'd replace Basic auth with a `/login` endpoint that issues a token. (Full implementation optional.)

`/hint` if the filter chain DSL or test security setup is tricky.

---

## Recap

- Spring Security is **secure by default**; you opt specific paths into being public.
- A **`SecurityFilterChain`** bean declares authentication (HTTP Basic here) and authorization (`permitAll`, `hasRole`, `authenticated`).
- Store **hashed** passwords with a **`PasswordEncoder`** (BCrypt); users come from a `UserDetailsService`.
- **Authentication** = who you are; **authorization** = what you may do. **JWT** enables stateless token auth for production APIs.

### Done when
- [ ] Spring Security is added; unauthenticated protected requests return 401.
- [ ] A `SecurityFilterChain` makes `/` (and H2 console) public and protects `/api/**`.
- [ ] Role rules work: `USER` can read, only `ADMIN` can delete (403 otherwise).
- [ ] Passwords are BCrypt-hashed via a `PasswordEncoder`.
- [ ] Existing tests pass with `spring-security-test` helpers.

Run `/review`, then `/next`. Reference: `solutions/lesson-10/`.

---

## Going deeper (optional)
- [Spring Security reference](https://docs.spring.io/spring-security/reference/index.html)
- [Securing a web application (guide)](https://spring.io/guides/gs/securing-web/)
- [JWT introduction](https://jwt.io/introduction)
