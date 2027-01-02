# Phone login and hotel permissions

## Follow a request

1. Call `GET /api/csrf` in Postman. Keep the session cookie and send the returned token using the returned header name on POST, PUT, PATCH and DELETE requests. Refresh the token after login or logout.
2. Send `POST /api/signup` with JSON fields `name`, `phone`, and `password`. A successful signup returns 201. A duplicate phone returns 409. Phone numbers are strings; use one consistent international format.
3. Signup assigns GUEST and stores a BCrypt hash. Jackson ignores the password hash in User JSON. The request DTO keeps the caller's proposed fields separate from the managed account.
4. Use the phone as the Basic Auth username or sign in through the browser form. DatabaseUserDetailsService looks up the phone, supplies the stored hash, and converts the role into a Spring authority. Spring's password encoder verifies the submitted password. Accounts created before hashing was implemented need a credential provisioned before they can log in.
5. When testing role changes, sign out and back in or use a fresh Postman session. Browser authentication caches the signed-in authorities for the session. Use HTTPS outside localhost.

## Permission rules

| Action | Who may perform it |
| --- | --- |
| Read hotels or sign up | Public |
| Read users, edit profiles, delete accounts | ADMIN |
| Create or delete hotels | ADMIN |
| Edit hotel details | ADMIN, or a MANAGER assigned to that hotel |
| Assign roles and staff hotels | ADMIN |

Receptionists and guests can browse hotels. Reception duties such as check-in will need booking endpoints in a later feature.

**Assign a manager.** As an admin, send `PATCH /api/user/{id}/role` with `{"role":"MANAGER","hotelId":1}`. Receptionists also require an existing hotel ID. For ADMIN and GUEST omit the hotel ID. Profile PUT and PATCH preserve the stored role, assignment and password hash.

**First administrator.** Register your own account with a password, then have a trusted database operator promote that specific account after verifying its ID and phone:

```sql
UPDATE users SET role = 'ADMIN' WHERE id = ? AND phone = ? AND role = 'GUEST';
```

Bind the verified values and confirm exactly one affected row. Subsequent assignments use the admin endpoint. The application creates no default administrator. Existing installations must enforce a unique, non-null phone column.

## Interview questions

**Why can a manager edit only one hotel?** The manager role describes a capability. The assigned hotel ID limits its scope. The controller checks both before updating the record.

**Where do checks run?** SecurityFilterChain handles URL rules, including public reads and the admin user directory. Method security checks hotel modifications before controller code runs. A future caller that bypasses the controller needs its own authorization boundary.

**Why can a valid password still yield 403?** Authentication establishes identity. Authorization checks the requested action. CSRF protection also rejects state-changing requests without a valid session token. Check both when diagnosing Postman requests.
