# Investment Application Approval Service — Angular frontend

Angular 22 standalone frontend for the Investment Application Approval Service.

## Requirements

- Node.js version supported by the installed Angular CLI (Angular 22.3 requires Node.js `^22.22.3`, `^24.15.0`, or newer supported releases).
- npm.
- Backend running at `http://localhost:8080` for local development.

## Run locally

```powershell
npm ci
npm start
```

Open `http://localhost:4200`.

The Angular development server proxies `/api/**` requests to `http://localhost:8080` using `proxy.conf.json`. This avoids requiring browser CORS configuration during local development. Change the proxy target if the backend uses another address or port.

## Authentication

The frontend loads mock users from `GET /api/auth/users`, then authenticates with `POST /api/auth/login` and stores the returned JWT in `sessionStorage`. The HTTP interceptor sends it as `Authorization: Bearer <token>`.

There is no backend logout endpoint in the current API contract. Logout therefore clears the browser's local token and selected-user state. The backend remains responsible for authorization; frontend route guards only control navigation and visibility.

## Implemented screens

- Login: choose a mock user and authenticate.
- Applications: status filtering, server-side pagination, and application navigation.
- Create application: title, description, amount, currency, category and category-dependent cost center.
- Application details: request information, EUR amount, approval progress, decision history, and approve/reject actions for approvers.

## API assumptions

- The backend is available at the proxy target configured in `proxy.conf.json`.
- The login response is `{ "accessToken": "..." }`.
- `GET /api/auth/users` returns an array of `{ "username": string, "role": "REQUESTER" | "APPROVER" }`.
- Application and reference-data response shapes match the Java records supplied with the assignment.
- The frontend uses the selected user's role from the mock-user endpoint for presentation and route navigation. Backend authorization is authoritative.

## Notes and limitations

- The JWT is kept in `sessionStorage` to survive refreshes within the current tab while ending with the tab's session. As with any browser-accessible token storage, an XSS vulnerability could expose it; a production system should evaluate an HttpOnly, Secure, SameSite cookie-based design.
- Logout is local-only until a backend logout/revocation endpoint is introduced.
- The currency input accepts a three-letter code. The backend determines whether an exchange rate is available.
- The UI displays server-side errors and validation messages but does not attempt to duplicate all backend business rules.
- No UI component library or global state-management library is used.
