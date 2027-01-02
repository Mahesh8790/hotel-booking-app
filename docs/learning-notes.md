# Hotel booking app learning notes

For the current database-backed login, CSRF setup and access rules, see
[Roles and permissions](roles-and-permissions.md). The default-login exercises below
describe the earlier in-memory configuration.

## Planned follow-up

- [Hotel pagination](hotel-pagination.md) covers the paginated API, tests and database trade-offs.

## Spring Security's default login

With the security starter and the default configuration, Spring Boot creates an in-memory development account. The app's MySQL `users` table holds the guest and staff records created through our API. Signing in with the default account exercises Spring Security's built-in login.

| Question | Answer |
| --- | --- |
| Where does the username come from? | Spring Boot gives `spring.security.user.name` the default value `user`. To verify it, search for the property in the reference below. |
| Where do I find the password? | Search the latest IntelliJ Run output for `Using generated security password:`. With the defaults, each restart generates a new password. |
| What is `DB_PASSWORD` for? | The app uses it to connect to MySQL. For the web login, use the generated security password instead. |

[Spring Boot application properties — default username](https://docs.spring.io/spring-boot/appendix/application-properties/index.html#application-properties.security.spring.security.user.name)

### What we observed with GET /api/hotels

| Request | Result |
| --- | --- |
| API request asking for JSON without credentials | `401 Unauthorized` with a `WWW-Authenticate: Basic` header. The header tells the client how to authenticate. |
| Postman request using Basic Auth with valid credentials | `200 OK` with the hotel list. Postman sends the credentials in the request's Authorization header. |
| Browser visit while signed out | Spring Security displays its login form. After sign-in, the browser returns to the hotel list and uses a session cookie on later requests. |

### Authentication and authorization

**Authentication** establishes who is calling. Our Postman test authenticated the default user.

**Authorization** decides whether that caller may perform an action. For example, we plan to allow only an admin to assign a manager role. Storing `ADMIN` or `MANAGER` on a User defines data that a future access rule can use. The rule still needs to be configured and enforced.

## How Spring finds and wires objects

### Where should a permission check live?

Request authorization checks the HTTP method and path before the request reaches a controller.
Our filter chain uses it for public hotel browsing and the admin-only user directory.
Method authorization checks the caller before a protected Spring bean method runs.
In this app, `@EnableMethodSecurity` enables `@PreAuthorize("hasRole('ADMIN')")`
on the hotel deletion controller method. A caller without the admin role is denied
before the method body can call the service. A future endpoint that calls the
service directly would need its own check, or the rule could move to the shared
service method.

[Spring Security method authorization](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)

**What is a bean?** A bean is an object managed by Spring's application context. In this app, Spring discovers the controller and service classes through component scanning. Spring Data also registers a repository proxy that implements `UserRepository`. This is why a service can call `findById` even though the repository interface has no method body of its own.

**What is dependency injection?** An object receives the collaborators it needs. For example, Spring passes a repository into the constructor of `HotelService`. With a single constructor, Spring can inject its arguments automatically. Constructor injection also lets a unit test supply a test repository directly.

**What do `@Configuration` and `@Bean` do?** The first marks a class where we can define beans. The second goes on a method and registers the object it returns. Our main application is in `com.example.hotelbookingapp`, so its default scan includes the `config` subpackage. The empty `SecurityConfig` class is discoverable now. An empty class defines no custom access rules.

**Where will our access rules run?** A `SecurityFilterChain` specifies which security filters apply to a request. Defining one as a bean lets us configure request authorization before a controller handles the request. Our first planned rule is public hotel browsing. Allowing `GET /api/hotels` should leave the user directory protected.

**Role, permission, and scope.** A role groups responsibilities, such as `MANAGER`. A permission describes an action, such as editing a hotel's details. Scope identifies the records the caller may act on. A manager editing hotel 3 needs both permission to edit and an assignment to hotel 3. The ID in the URL identifies the target. Authentication identifies the caller.

## Trace a hotel lookup in an interview

**How do I identify the caller?** Spring Security keeps the current request's
`Authentication` in its security context. A Spring MVC controller can accept
`Authentication authentication` as a method parameter. Inspect
`authentication.getName()` for the caller's username and
`authentication.getAuthorities()` for the granted authority names.
For example, on GET /api/user/5, 5 identifies the record being requested.
The caller can be a different person. With the default role prefix,
`hasRole("ADMIN")` looks for `ROLE_ADMIN` among the caller's authorities.

**Exercise: public hotel browsing.** Match GET together with the two hotel read paths.
Spring Security checks authorization rules in declaration order, so put the specific public
routes before the catch-all rule that requires authentication. Test without credentials:
the hotel list should return 200, while the user list should still require sign-in.

Verified after restarting: unauthenticated GET requests to `/api/hotels` and
`/api/hotel/1` returned 200. For `/api/users`, a request accepting JSON received
401, while a request accepting HTML received a 302 redirect to `/login`.

**Next exercise: restrict the user directory.** Put a GET rule for `/api/users` and
`/api/user/{id}` before the catch-all rule. In the default role convention,
`hasRole("ADMIN")` checks for the authority `ROLE_ADMIN` on the authenticated caller.
The default login has no admin authority. A JSON request using that login should receive
403 for the directory. Without credentials the same request should receive 401.

Observed in Postman for the same GET /api/users request: the previous run's password
produced 401. Using the current password produced 403. Authentication succeeded on
the second request, and the admin-only authorization rule denied access.

For an authenticated `GET /api/hotel/1`, walk through the request in this order:

1. Spring Security processes the request. If access is granted, Spring MVC routes it to the controller and binds the URL segment to a `Long` using `@PathVariable`.
2. The controller calls the service. The repository's `findById` asks the JPA provider, Hibernate, to load the row. JDBC and the MySQL driver provide access to the database.
3. For a match, the controller returns a `ResponseEntity` with status 200. Jackson serializes the Hotel into JSON. For a missing ID, our controller returns 404.

**How does POST differ?** With a JSON request, Spring MVC uses Jackson to deserialize the request body into a Hotel before calling the controller. Hibernate handles persistence when the service saves it. Serialization and persistence are separate jobs even when they use the same Java class.

## Java and persistence basics from this project

| Interview question | Example answer |
| --- | --- |
| When does Java supply a default constructor? | When the class declares no constructors. Hotel gets one automatically. User declares a three-argument constructor, so we explicitly added the no-argument constructor JPA needs to load it. |
| What does package-private mean? | A constructor with no access modifier can be called by classes in its package. A public constructor can also be called from other packages. |
| Why use `Long` for a generated ID? | A new entity can have a null ID until it is persisted. Compare two non-null boxed IDs with `equals` for numeric equality. For two primitive `long` values, use `==`. |
| What is the difference between an empty list and an empty Optional? | `findAll()` returns a list with zero elements when there are no rows. `findById(id)` returns an empty Optional when that particular row is missing. Calling `orElse(null)` explicitly converts the latter to null. |
| Why store role names? | `@Enumerated(EnumType.STRING)` stores names such as GUEST. Reordering the Java constants keeps existing values meaningful. Renaming a constant requires planning for the stored values. |

## HTTP decisions worth explaining

**Why copy the password hash during a profile PUT?** Imagine a user changes their
phone number. Jackson creates a fresh User from the request body. Because
`passwordHash` has `@JsonIgnore`, the incoming object's hash is null. The annotation
controls JSON input and output; Hibernate still maps the field to a database column.
Saving the incoming entity as-is could overwrite a stored hash with null.
`UserService.update()` copies the existing role and hash onto the incoming user
before saving it. This preserves the login credential during a profile change.

**Why does PATCH need no copy?** `UserService.patch()` loads the existing user,
changes only the supplied name or phone, and saves that object. Its hash is already
present. Neither profile operation needs the user's original password.

- **PUT and PATCH.** PUT replaces the editable fields of a resource. PATCH applies a partial change. A phone-only user PATCH preserves the name and role. Our profile PUT preserves the stored role as well, since assigning staff roles is a separate responsibility.
- **URL IDs and generated IDs.** Spring binds a path variable and a JSON body separately. For hotel PUT, we check the target exists and assign the URL ID before saving the replacement. In an earlier test, saving the body with a null ID inserted another hotel.
- **Status codes.** Use 201 for a newly created resource, 204 for success with an empty body, 400 for invalid input, and 404 for a missing resource. A 401 response challenges the client to authenticate. An authenticated caller without the required permission can receive 403. These are design choices to explain and verify against actual endpoint responses.
- **Response shape.** Our user-list endpoint returns a message for an empty result and an array otherwise. A client must handle both shapes. Returning an array consistently, including `[]`, makes list processing simpler.
