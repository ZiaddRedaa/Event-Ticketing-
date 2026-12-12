# Event Ticketing System

API reference and frontend handoff. Use this guide to connect the frontend to the Gateway, implement the customer and staff flows, and check the current request and response contracts. Examples are illustrative and follow the application controllers and DTOs.

## Table of Contents

- [Quick Start](#quick-start)
- [Scope of This Guide](#scope-of-this-guide)
- [Shared Request Conventions](#shared-request-conventions)
- [API Reference](#api-reference)
  - [Auth](#auth)
  - [Profile and Admin Users](#profile-and-admin-users)
  - [Events and Categories (Public)](#events-and-categories-public)
  - [Organizer Events](#organizer-events)
  - [Admin Event Moderation and Categories](#admin-event-moderation-and-categories)
  - [Ticket Types and Inventory](#ticket-types-and-inventory)
  - [Customer Bookings](#customer-bookings)
  - [Organizer Bookings](#organizer-bookings)
- [Internal API](#internal-api)
- [Frontend Integration](#frontend-integration)
- [Frontend Pages](#frontend-pages)
- [Frontend States](#frontend-states)
- [Suggested Build Order](#suggested-build-order)
- [Current API Boundaries](#current-api-boundaries)

---

## Quick Start

| | |
| --- | --- |
| **Gateway base URL** | `http://localhost:8180` |
| **Start the stack** | `docker compose up --build -d` |
| **First request** | `GET http://localhost:8180/api/categories` |

Run the command from the project root with Docker Desktop running. Wait until **AUTH**, **EVENT**, **TICKET**, and **BOOKING** are `UP` in the Eureka dashboard on port `8761`. Every browser-facing path in this guide starts at the Gateway.

## Scope of This Guide

| Section | Coverage |
| --- | --- |
| API reference | Auth, profile, users and roles, events, categories, ticket inventory, and bookings. |
| Internal API | Two service-to-service operations called by Booking. Browser integration uses the public Gateway paths. |
| Frontend handoff | HTTP setup, login flow, error states, screen routes, and endpoint mappings by role. |

The reference covers **29 Gateway endpoints** (including both customer registration paths) and **2 internal application endpoints**. Eureka registration and its dashboard are infrastructure operations.

## Shared Request Conventions

- **JSON requests**: Send `Content-Type: application/json` when a request has a JSON body.
- **Protected requests**: Send `Authorization: Bearer <accessToken>`. The role shown under an endpoint is enforced by the backend.
- **Pagination**: Use zero-based `page` and `size`. Defaults are `0` and `20`. Size runs from 1 to 100. Paged responses contain `content`, `page`, `size`, `totalElements`, and `totalPages`.
- **Dates**: Send `YYYY-MM-DD` for catalog filtering. Date-time fields use ISO local date-time, for example `2027-07-10T19:00:00`, without a timezone suffix. Choose future dates when testing.
- **Example IDs**: Use IDs returned by your running app. Values such as event `7` and booking `42` are example data.

---

## API Reference

### Endpoint Summary

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| POST | `/api/auth/register/client` | Public | Create an ACTIVE customer account |
| POST | `/api/auth/register` | Public | Alias for customer registration |
| POST | `/api/auth/register/organizer` | Public | Create a PENDING organizer account |
| POST | `/api/auth/login` | Public | Exchange credentials for an access token |
| GET | `/api/users/me` | Signed in | Read current account |
| PATCH | `/api/users/me` | Signed in | Update name and/or phone |
| GET | `/api/admin/users` | ADMIN | List and filter accounts |
| POST | `/api/admin/users` | ADMIN | Create an ADMIN account |
| PATCH | `/api/admin/users/{id}/role` | ADMIN | Change a user's role |
| PATCH | `/api/admin/users/{id}/status` | ADMIN | Change account status |
| PATCH | `/api/admin/organizers/{id}/approve` | ADMIN | Approve a PENDING organizer |
| GET | `/api/events` | Public | List published events |
| GET | `/api/events/{id}` | Public | Get one published event |
| GET | `/api/categories` | Public | List categories |
| GET | `/api/organizer/events` | ORGANIZER | List owned events |
| GET | `/api/organizer/events/{id}` | ORGANIZER | Read one owned event |
| POST | `/api/organizer/events` | ORGANIZER | Create an event (submitted for review) |
| PUT | `/api/organizer/events/{id}` | ORGANIZER | Replace details of a PENDING/REJECTED event |
| GET | `/api/admin/events` | ADMIN | Moderation queue of PENDING events |
| PATCH | `/api/admin/events/{id}/approve` | ADMIN | Publish a PENDING event |
| PATCH | `/api/admin/events/{id}/reject` | ADMIN | Reject a PENDING event with a reason |
| POST | `/api/admin/categories` | ADMIN | Create a category |
| GET | `/api/tickets/events/{eventId}/types` | Public | List ticket types for a published event |
| POST | `/api/tickets/events/{eventId}/types` | ORGANIZER | Create a ticket type for an owned event |
| POST | `/api/bookings` | CLIENT | Create a confirmed booking |
| GET | `/api/bookings` | CLIENT | List booking history |
| GET | `/api/bookings/{bookingId}` | CLIENT | Get one owned booking |
| POST | `/api/bookings/{bookingId}/cancel` | CLIENT | Cancel an owned booking |
| GET | `/api/bookings/events/{eventId}` | ORGANIZER | List active bookings for an owned event |

---

### Auth

*Code reference: `AuthController`, `AuthService`, and Auth request/response records.*

#### `POST /api/auth/register/client`

**Public.** Create an ACTIVE customer account.

```json
{
  "name": "Mona Adel",
  "email": "mona@example.com",
  "phone": "01012345678",
  "password": "DemoPass123"
}
```

**201** — plain-text response:

```
Account created successfully
```

Duplicate email returns `409`.

#### `POST /api/auth/register`

**Public.** Alias for customer registration. Same input and response as `/api/auth/register/client`. Pick one path for the frontend.

#### `POST /api/auth/register/organizer`

**Public.** Create a PENDING organizer account.

```json
{
  "name": "Omar Ali",
  "email": "omar@example.com",
  "phone": "01112345678",
  "password": "DemoPass123"
}
```

**201** — plain-text response:

```
Waiting for admin approval
```

Show a waiting-for-approval state after registration.

#### `POST /api/auth/login`

**Public.** Exchange email and password for an access token.

```json
{ "email": "mona@example.com", "password": "DemoPass123" }
```

**200**

```json
{ "accessToken": "<example-jwt>", "tokenType": "Bearer", "expiresIn": 900 }
```

`expiresIn` is in seconds. Invalid credentials or an inactive account returns `401`. A rate-limited request returns `429` with `Retry-After: 60`.

> **Registration validation:** name 3–100 characters, email up to 254, an 11-digit Egyptian mobile number beginning `010`, `011`, `012`, or `015`, and a password of at least 8 characters and no more than 72 UTF-8 bytes.

---

### Profile and Admin Users

*Code reference: `ProfileController`, `AdminController`, `ProfileService`, `AdminService`, and Auth DTOs.*

#### `GET /api/users/me`

**Signed in.** Read the current account, including its role and status.

**200**

```json
{
  "id": 11,
  "name": "Mona Adel",
  "email": "mona@example.com",
  "phone": "01012345678",
  "role": "CLIENT",
  "status": "ACTIVE"
}
```

#### `PATCH /api/users/me`

**Signed in.** Update the current account's name, phone, or both.

```json
{ "name": "Mona Ahmed" }
```

**200** — returns the updated account (same shape as `GET /api/users/me`).

Provide at least one changed field. Name must be 3–100 characters after trimming. Phone follows the registration format.

#### `GET /api/admin/users`

**ADMIN.** List and filter accounts by role and status.

```
GET /api/admin/users?role=ORGANIZER&status=PENDING&page=0&size=20
```

**200**

```json
{
  "content": [
    {
      "id": 9,
      "name": "Omar Ali",
      "email": "omar@example.com",
      "phone": "01112345678",
      "role": "ORGANIZER",
      "status": "PENDING",
      "approvedAt": null,
      "approvedBy": null
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

- **Roles:** `CLIENT`, `ORGANIZER`, `ADMIN`
- **Account statuses:** `PENDING`, `ACTIVE`, `REJECTED`, `SUSPENDED`
- Both filters are optional.

#### `POST /api/admin/users`

**ADMIN.** Create an ACTIVE administrator account.

```json
{
  "name": "Nour Hassan",
  "email": "nour@example.com",
  "phone": "01212345678",
  "password": "DemoPass123"
}
```

**201**

```json
{
  "id": 15,
  "name": "Nour Hassan",
  "email": "nour@example.com",
  "phone": "01212345678",
  "role": "ADMIN",
  "status": "ACTIVE",
  "approvedAt": null,
  "approvedBy": null
}
```

Uses registration fields. The server assigns `ADMIN` and `ACTIVE`. Duplicate email returns `409`.

#### Admin Account Actions

*Code reference: `AdminController` and `AdminService`. Use the returned account state to update the users table.*

##### `PATCH /api/admin/users/{id}/role`

**ADMIN.** Change a user's role.

```
PATCH /api/admin/users/11/role
```

```json
{ "role": "ORGANIZER" }
```

**200** — returns the updated user (with `role: "ORGANIZER"`, `status: "PENDING"`, etc.).

Role changes can also change status and invalidate the user's tokens. Promotion to `ADMIN` requires an active account. A change that removes the last active admin returns `409`.

##### `PATCH /api/admin/users/{id}/status`

**ADMIN.** Update the account status.

```
PATCH /api/admin/users/11/status
```

```json
{ "status": "SUSPENDED" }
```

**200** — returns the updated user.

`PENDING` and `REJECTED` apply to organizers. The last active administrator is protected. Refresh the table after success.

##### `PATCH /api/admin/organizers/{id}/approve`

**ADMIN.** Approve a PENDING organizer account.

```
PATCH /api/admin/organizers/9/approve
```

**200** — plain text, no request body:

```
Organizer approved successfully
```

The account becomes `ACTIVE`. An account that is not a pending organizer returns `409`.

#### Access to the Admin Screens

Sign in with an existing ACTIVE administrator. On a fresh database, the backend team can provision the first admin with Auth settings under `auth.bootstrap-admin`: `enabled`, `name`, `email`, `phone`, and `password`. This bootstrap runs inside Auth at startup.

---

### Events and Categories (Public)

*Code reference: `EventController`, `CategoryController`, `EventService`, `EventDetails`, and `EventPage`.*

#### `GET /api/events`

**Public.** List published ACTIVE events with optional filters.

```
GET /api/events?title=Jazz&categoryId=3&date=2027-07-10&page=0&size=20
```

**200**

```json
{
  "content": [
    {
      "id": 7,
      "organizerId": 9,
      "title": "Summer Jazz Night",
      "description": "Live jazz at the waterfront.",
      "venue": "Harbor Hall",
      "category": { "id": 3, "name": "Music" },
      "date": "2027-07-10T19:00:00",
      "endDate": "2027-07-10T22:00:00"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

Each filter is optional. Search by title, filter by category ID and start date, and reset `page` to `0` when filters change. Results sort by start date and event ID. Check the start date separately to decide whether booking is available.

#### `GET /api/events/{id}`

**Public.** Get one published event.

```
GET /api/events/7
```

**200** — a flat event object with a nested category:

```json
{
  "id": 7,
  "organizerId": 9,
  "title": "Summer Jazz Night",
  "description": "Live jazz at the waterfront.",
  "venue": "Harbor Hall",
  "category": { "id": 3, "name": "Music" },
  "date": "2027-07-10T19:00:00",
  "endDate": "2027-07-10T22:00:00"
}
```

Missing or unpublished events return `404`.

#### `GET /api/categories`

**Public.** Get the category list for filter and form options.

**200**

```json
[{ "id": 3, "name": "Music" }]
```

The response is an array. Submit the selected category's `id` as `categoryId`.

---

### Organizer Events

*Code reference: `OrganizerEventController`, `EventService`, `EventRequest`, `EventDetails`, and `EventResponse`.*

#### `GET /api/organizer/events`

**ORGANIZER.** List events owned by the signed-in organizer.

```
GET /api/organizer/events?page=0&size=20
```

**200**

```json
{
  "content": [
    {
      "event": {
        "id": 7,
        "organizerId": 9,
        "title": "Summer Jazz Night",
        "description": "Live jazz at the waterfront.",
        "venue": "Harbor Hall",
        "category": { "id": 3, "name": "Music" },
        "date": "2027-07-10T19:00:00",
        "endDate": "2027-07-10T22:00:00"
      },
      "status": "PENDING",
      "approvedBy": null,
      "approvedAt": null,
      "rejectionReason": null
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

Each list item wraps its details in `event` and includes review `status` and `rejectionReason`.

#### `GET /api/organizer/events/{id}`

**ORGANIZER.** Read one owned event, including an unpublished event.

```
GET /api/organizer/events/7
```

**200** — flat event object (same shape as `GET /api/events/{id}`).

Use this flat response to prefill an edit form and read the event status. Get the rejection reason from the organizer list. A missing or unowned event returns `404`.

#### Organizer Form Data

Load category suggestions with `GET /api/categories`. On create or edit, send `categoryId` for an existing selection or `categoryName` for typed input. The service trims the name, reuses a matching category regardless of letter case, or inserts a new category with a generated ID. The response includes the selected or created category under `event.category`.

#### `POST /api/organizer/events`

**ORGANIZER.** Create an event and submit it for review. Send `multipart/form-data` with an `event` part of type `application/json` and an optional `image` file part.

The `event` part contains these fields:

```json
{
  "title": "Summer Jazz Night",
  "description": "Live jazz at the waterfront.",
  "venue": "Harbor Hall",
  "categoryId": 3,
  "date": "2027-07-10T19:00:00",
  "endDate": "2027-07-10T22:00:00"
}
```

**201**

```json
{
  "event": {
    "id": 7,
    "organizerId": 9,
    "title": "Summer Jazz Night",
    "description": "Live jazz at the waterfront.",
    "venue": "Harbor Hall",
    "category": { "id": 3, "name": "Music" },
    "date": "2027-07-10T19:00:00",
    "endDate": "2027-07-10T22:00:00",
    "imagePath": "b05799b3-934e-4faf-ab28-23d2c035c3b1.jpg",
    "status": "PENDING"
  },
  "status": "PENDING",
  "approvedBy": null,
  "approvedAt": null,
  "rejectionReason": null
}
```

The initial status is `PENDING`. The event object includes `imagePath`, the stored file's relative path, or null for events without an image. The owner can load the image with `GET /api/organizer/events/{id}/image`. Once the event is published, `GET /api/events/{id}/image` serves the same image publicly.

#### `PUT /api/organizer/events/{id}`

**ORGANIZER.** Replace the details of an owned `PENDING` or `REJECTED` event. A JSON request keeps the current image. To replace the image, send `multipart/form-data` with the same `event` and `image` parts as creation.

```
PUT /api/organizer/events/7
```

```json
{
  "title": "Summer Jazz Night",
  "description": "Live jazz at the waterfront.",
  "venue": "Harbor Hall, Room 2",
  "categoryId": 3,
  "date": "2027-07-10T19:00:00",
  "endDate": "2027-07-10T22:00:00"
}
```

**200** — same shape as the create response, with the updated details.

Send the complete form. Editing a rejected event resubmits it as `PENDING`. An event in another status returns `409`.

> **Event form rules:** title and venue max 100 characters, description max 255, an existing `categoryId`, a future start, and an end strictly after the start. An unknown category returns `404`.

---

### Admin Event Moderation and Categories

*Code reference: `AdminEventController`, `CategoryController`, `EventService`, and `CategoryService`.*

#### `GET /api/admin/events`

**ADMIN.** List the moderation queue of PENDING events.

```
GET /api/admin/events?page=0&size=20
```

**200** — same paged shape as `GET /api/organizer/events`. Use `event.id` from the queued item for moderation actions.

#### `PATCH /api/admin/events/{id}/approve`

**ADMIN.** Publish a PENDING event by setting it to ACTIVE.

```
PATCH /api/admin/events/7/approve   (no body)
```

**200**

```json
{
  "event": { "id": 7, "title": "Summer Jazz Night", "...": "..." },
  "status": "ACTIVE",
  "approvedBy": 1,
  "approvedAt": "2027-06-01T11:00:00",
  "rejectionReason": null
}
```

#### `PATCH /api/admin/events/{id}/reject`

**ADMIN.** Reject a PENDING event and record the reason.

```
PATCH /api/admin/events/7/reject
```

```json
{ "reason": "Please confirm the venue details." }
```

**200**

```json
{
  "event": { "id": 7, "title": "Summer Jazz Night", "...": "..." },
  "status": "REJECTED",
  "approvedBy": null,
  "approvedAt": null,
  "rejectionReason": "Please confirm the venue details."
}
```

Reason is required, max 255 characters. Approve and reject both return `404` for a missing event and `409` for an event no longer pending.

#### `POST /api/admin/categories`

**ADMIN.** Create a category for the catalog and organizer forms.

```json
{ "name": "Music" }
```

**201**

```json
{ "id": 3, "name": "Music" }
```

Name is required, max 100 characters. Duplicate names return `409`. Use `GET /api/categories` to refresh the available list.

---

### Ticket Types and Inventory

*Code reference: Ticket controllers, `TicketService`, and Ticket DTOs.*

#### `GET /api/tickets/events/{eventId}/types`

**Public.** List ticket types for a published event.

```
GET /api/tickets/events/7/types
```

**200**

```json
[
  {
    "id": 3,
    "eventId": 7,
    "name": "General Admission",
    "price": 250.0,
    "totalQuantity": 100,
    "availableQuantity": 100,
    "saleStart": "2027-06-10T09:00:00"
  }
]
```

Returns an array. An unpublished or missing event returns `404`, including when the caller is its organizer. An empty array means the published event has no ticket types.

#### `POST /api/tickets/events/{eventId}/types`

**ORGANIZER.** Create a ticket type for an owned event.

```
POST /api/tickets/events/7/types
```

```json
{
  "name": "General Admission",
  "price": 250.0,
  "totalQuantity": 100,
  "saleStart": "2027-06-10T09:00:00"
}
```

**201** — returns the created ticket type (same shape as the list item above).

Name required, max 100 characters. Price is nonnegative with up to 17 integer digits and 2 decimal places. `totalQuantity` is positive. `saleStart` is optional and must precede the event start. New stock starts at `totalQuantity`.

---

### Customer Bookings

*Code reference: `BookingController`, `BookingService`, `BookingRepository`, and Booking response records.*

#### `POST /api/bookings`

**CLIENT.** Reserve a ticket and create a confirmed booking.

```json
{ "eventId": 7, "ticketTypeId": 3, "quantity": 1 }
```

**201**

```json
{
  "bookingId": 42,
  "eventId": 7,
  "ticketTypeId": 3,
  "ticketTypeName": "General Admission",
  "quantity": 1,
  "bookedAt": "2027-06-20T12:30:00",
  "cancelledAt": null
}
```

Both IDs must be positive. `quantity` must be `1`. A duplicate active booking for the event, a started event, closed sales, or insufficient inventory can return `409`.

#### `GET /api/bookings`

**CLIENT.** List the customer's confirmed booking history.

```
GET /api/bookings?page=0&size=20
```

**200** — paged response of booking objects (same shape as above in `content`).

Includes cancelled records. A non-null `cancelledAt` identifies a cancelled booking.

#### `GET /api/bookings/{bookingId}`

**CLIENT.** Get one confirmed booking owned by the customer.

```
GET /api/bookings/42
```

**200** — a single booking object. Missing bookings and bookings belonging to another customer return `404`.

#### `POST /api/bookings/{bookingId}/cancel`

**CLIENT.** Cancel an owned booking and release its inventory.

```
POST /api/bookings/42/cancel
```

**200** — returns the booking with `cancelledAt` populated (e.g. `"2027-06-21T10:15:00"`).

No body. Cancelling an already cancelled booking returns its existing state. A booking for an event that has started returns `409`.

---

### Organizer Bookings

*Code reference: `BookingController`, `BookingService`, `BookingRepository`, and `OrganizerBookingResponse`.*

#### `GET /api/bookings/events/{eventId}`

**ORGANIZER.** List active confirmed bookings for an owned event.

```
GET /api/bookings/events/7?page=0&size=20
```

**200**

```json
{
  "content": [
    {
      "bookingId": 42,
      "customerId": 11,
      "customerName": "Mona Adel",
      "bookedAt": "2027-06-20T12:30:00",
      "tickets": [
        { "ticketTypeId": 3, "ticketTypeName": "General Admission", "quantity": 1 }
      ]
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

The backend verifies event ownership. Cancelled bookings are excluded. Read `quantity` from each element of `tickets`. This response differs from the customer's booking response.

#### Booking Data for the UI

| Field or action | Frontend handling |
| --- | --- |
| `bookingId` | Use as the key in list and detail routes. Save it from the create response. |
| `eventId` | Use `GET /api/events/{id}` when an event title or venue is needed. Customer booking responses contain IDs and ticket data. |
| `bookedAt` and `cancelledAt` | Display the booking timestamp and derive the visible booking state from `cancelledAt`. |
| Availability | Refresh ticket availability after booking or cancellation. Stock shown in the UI can change before the request is submitted. |
| Owned event bookings | Render `customerName`, `bookedAt`, and the ticket lines. Use `content`, `page`, and `totalPages` for the list. |

---

## Internal API

> These endpoints are service-to-service only. Booking calls `http://ticket-service:8083` with a CLIENT bearer token and an `X-Booking-Service-Key` header. **Keep the service key on the backend and out of the browser API client.**

#### `POST /internal/ticket-reservations`

Reserve inventory for a ticket type and event.

```json
{
  "eventId": 7,
  "ticketTypeId": 3,
  "quantity": 1,
  "eventStartsAt": "2027-07-10T19:00:00"
}
```

**200**

```json
{ "ticketTypeName": "General Admission" }
```

Returns `404` for a ticket type that does not belong to the event and `409` for closed sales or insufficient stock.

#### `POST /internal/ticket-reservations/release`

Return previously reserved inventory. Same request body as above.

**200**

```json
{ "ticketTypeName": "General Admission" }
```

Returns `409` if the requested release exceeds the number reserved.

---

## Frontend Integration

Set up one API client before building screens. Use the application API through the Gateway at `http://localhost:8180`.

### Local Development and Login

Use relative `/api` URLs in the frontend and forward `/api` through a development proxy to `http://localhost:8180`, keeping the `/api` prefix. The Gateway has no explicit browser CORS configuration, so a same-origin proxy lets the browser send JSON and `Authorization` headers from the frontend dev server.

If you use Vite, add this to `vite.config.js` or `vite.config.ts`:

```js
server: { proxy: { "/api": "http://localhost:8180" } }
```

After `POST /api/auth/login`:

1. Keep `accessToken` in the frontend's auth state.
2. Call `GET /api/users/me` to load the current role and profile.
3. Use `CLIENT`, `ORGANIZER`, or `ADMIN` to choose the navigation.
4. Use `expiresIn` to track the 900-second session.
5. On logout, clear the frontend's token and profile.

The current API supports reauthentication through login (there is no token refresh).

### Shared Request Helper

```js
async function api(path, { method = "GET", token, body } = {}) {
  const headers = {};
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const res = await fetch(path, {
    method, headers,
    body: body === undefined ? undefined : JSON.stringify(body)
  });
  const text = await res.text();
  const type = res.headers.get("content-type") || "";
  let data = text || null;
  if (text && type.includes("json")) {
    try { data = JSON.parse(text); } catch { /* Keep the response text. */ }
  }
  if (!res.ok) {
    throw Object.assign(new Error(`HTTP ${res.status}`), {
      status: res.status, data,
      requestId: res.headers.get("X-Request-Id"),
      retryAfter: res.headers.get("Retry-After")
    });
  }
  return data;
}

const session = await api("/api/auth/login", { method: "POST",
  body: { email, password } });
const me = await api("/api/users/me", { token: session.accessToken });
```

Use `URLSearchParams` for filters. Handle both JSON and text responses: registration and organizer approval return text, and a rate-limited login can have an empty body.

---

## Frontend Pages

The URLs in the first column are **suggested frontend routes**. The HTTP calls point to the current backend.

### Visitors and Customers

| Frontend page | Calls through the Gateway | What to build |
| --- | --- | --- |
| `/` or `/events` — Event catalog | `GET /api/events`<br>`GET /api/categories` | Show published events. Add title, category, date, and pagination controls. Show loading and empty states. |
| `/events/:id` — Event detail and booking | `GET /api/events/{id}`<br>`GET /api/tickets/events/{eventId}/types`<br>`POST /api/bookings` | Show event details and ticket types. Ask signed-in customers to confirm one ticket. On `201`, use `bookingId` to open the booking detail. |
| `/login` — Sign in | `POST /api/auth/login`<br>`GET /api/users/me` | Show login errors and rate-limit feedback. Send the user to their role's workspace or return to the event they were viewing. |
| `/register` — Customer sign-up | `POST /api/auth/register/client` | Collect name, email, phone, and password. Show the text success response and offer sign-in. |
| `/register/organizer` — Organizer sign-up | `POST /api/auth/register/organizer` | Use the same request fields. Show the pending-approval message. |
| `/account` — Profile | `GET /api/users/me`<br>`PATCH /api/users/me` | Display account data, then allow name and phone updates. Shared by all signed-in roles. |
| `/bookings` — My bookings | `GET /api/bookings` | List owned bookings and their current state. Paginate using the backend metadata. |
| `/bookings/:id` — Booking details | `GET /api/bookings/{bookingId}`<br>`POST /api/bookings/{bookingId}/cancel` | Show the ticket and booking timestamp. Confirm cancellation and update the screen from the returned booking. |

A booking confirmation can be the existing booking detail screen immediately after creation. The organizer waiting-for-approval state can be part of the registration screen.

### Organizers and Administrators

Use role-based navigation and route guards for these workspaces. The backend validates role and ownership for each request.

| Frontend page | Calls through the Gateway | What to build |
| --- | --- | --- |
| `/organizer/events` — My events | `GET /api/organizer/events` | Show owned events and their review status. Display `rejectionReason` where applicable. |
| `/organizer/events/new` — New event | `GET /api/categories`<br>`POST /api/organizer/events` | Build the event form. Send the category ID and show the `PENDING` result after submission. |
| `/organizer/events/:id` — Event workspace | `GET /api/organizer/events/{id}`<br>`PUT /api/organizer/events/{id}`<br>`GET /api/categories` | Prefill the event form and edit pending or rejected events. Use the organizer list response for status and review metadata. |
| `/organizer/events/:id/tickets` — Ticket setup | `POST /api/tickets/events/{eventId}/types`<br>`GET /api/tickets/events/{eventId}/types` | Create ticket types. The GET is available after publication. For a pending event, show the create result and explain when the list is available. |
| `/organizer/events/:id/bookings` — Event bookings | `GET /api/bookings/events/{eventId}` | List active bookings with customer names and ticket lines. |
| `/admin/events` — Review queue | `GET /api/admin/events`<br>`PATCH /api/admin/events/{id}/approve`<br>`PATCH /api/admin/events/{id}/reject` | Show queued details. Confirm approval or collect a rejection reason. Refresh the queue after action. |
| `/admin/users` — Users and organizers | `GET /api/admin/users`<br>`POST /api/admin/users`<br>`PATCH /api/admin/users/{id}/role`<br>`PATCH /api/admin/users/{id}/status`<br>`PATCH /api/admin/organizers/{id}/approve` | Filter users, add admins, and manage roles or status. Use an `ORGANIZER` + `PENDING` filter for the approval queue. |
| `/admin/categories` — Categories | `GET /api/categories`<br>`POST /api/admin/categories` | List categories and add a new category. Refetch after creation. |

---

## Frontend States

Use this as the acceptance checklist for the first connected version.

| State | Expected UI behavior |
| --- | --- |
| Loading and empty | Separate network loading from a valid empty array or empty `content`. Disable repeat submits while a mutation is pending. |
| `400` | Check input and request shape. Show form feedback. The API can return a generic error rather than field-by-field messages. |
| `401` | For login, show a credentials or account error. For a previously authenticated request, clear expired or invalid session state and prompt for sign-in. |
| `403` / `404` | Show an access-denied or unavailable-resource state as appropriate. A `404` can also mean the event is unpublished or the record belongs to someone else. |
| `409` | Explain the conflict in context. Reload ticket availability after a booking conflict and reload queues after a moderation conflict. |
| `429` | On login, wait for the `Retry-After` period before offering another attempt. |
| `5xx` / network | Show a retry state for reads. For an uncertain write, reload current state before retrying. Include the request ID when reporting an error. |

## Suggested Build Order

1. Connect the development proxy and test the catalog and categories requests.
2. Build sign-in, both registration forms, profile, and role-based navigation.
3. Build event details and the customer booking and cancellation flow.
4. Build organizer forms and event booking views, then the administrator review and account tools.

## Demo Data Walkthrough

To prepare data for an end-to-end demo:

1. Use an active admin to create a category and approve a registered organizer.
2. Sign in as that organizer and submit a future event.
3. Have the admin approve the event.
4. As the organizer, create a ticket type.
5. Register and sign in as a customer, then book, view, and cancel the reservation.

## Current API Boundaries

Keep these out of the connected first version:

- Payments
- Password reset
- Token refresh
- Sending account emails
- Editing or deleting ticket types

Organizer and admin landing views can link to the supported pages. Keep Eureka and the internal Ticket endpoints out of the browser API client.
