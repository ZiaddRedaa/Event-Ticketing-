# Event Ticketing System

An educational project for managing events, tickets, and bookings with **Spring Boot** and **SQL Server**. Organizers create events and define ticket types, administrators review events, and customers browse available events, book tickets, and cancel their bookings. Booking a ticket reduces available inventory, and canceling a booking restores it.

## Components

| Component | Role |
| --- | --- |
| **API Gateway** | Receives API requests on port `8180` and routes them to the appropriate service. |
| **Eureka** | Registers service addresses so the gateway can find services by name. Its dashboard runs on port `8761`. |
| **Auth** | Handles registration, login, account and role management, and JWT issuance. |
| **Event** | Lists events and categories and supports event management and review. |
| **Ticket** | Manages ticket types and availability, reserves inventory, and releases it. |
| **Booking** | Creates, lists, and cancels bookings in coordination with the other services. |
| **SQL Server** | Hosts four databases, one for each business service. |

The backend exposes a REST API. The [frontend directory](frontend/) contains a starter HTML page. You can try the API with Postman or `curl`.

## Run Locally

Start **Docker Desktop** and wait for the Docker Engine to be ready. Open PowerShell or a terminal in the directory containing [docker-compose.yml](docker-compose.yml) and run:

```powershell
docker compose up --build -d
```

Docker Compose starts SQL Server, initializes the databases and application accounts, and starts the services. The local demo comes configured, so you can run it without creating a `.env` file or entering a password. The first startup may take a few minutes to download images and build the applications.

If an existing SQL Server volume was initialized with a different administrator password, set `MSSQL_SA_PASSWORD` to that password to reuse the volume.

## Try the API

Check the container status:

```powershell
docker compose ps -a
```

When `sqlserver-init` shows `Exited (0)`, database initialization is complete. Open the [Eureka dashboard](http://localhost:8761) and wait for `AUTH`, `EVENT`, `TICKET`, and `BOOKING` to show as `UP`. Then try these public endpoints:

```powershell
curl.exe -i http://localhost:8180/api/events
curl.exe -i http://localhost:8180/api/categories
```

Both requests should return `200 OK` with a JSON response. The lists may be empty until you add data. If you see `503` during startup, give the gateway time to refresh its service registry and try again.

| Action | Endpoint at `http://localhost:8180` |
| --- | --- |
| Register a customer | `POST /api/auth/register` |
| Log in | `POST /api/auth/login` |
| List events | `GET /api/events` |
| List ticket types for an event | `GET /api/tickets/events/{eventId}/types` |
| Book a ticket | `POST /api/bookings` |
| Cancel a booking | `POST /api/bookings/{bookingId}/cancel` |

Protected endpoints require an `Authorization: Bearer <token>` header and the appropriate user role.

## View Logs and Stop the Stack

The AOP logging records service operation durations and outcomes. HTTP logs include response status codes and a `requestId` to trace requests across services. Each application writes a separate log file under `/app/data/logs` in Docker.

```powershell
docker compose logs -f --tail 50
docker compose exec api-gateway ls /app/data/logs
docker compose exec api-gateway tail -n 30 /app/data/logs/api.log
```

Press `Ctrl+C` to exit the live log stream. To stop the containers while keeping database data and logs, run:

```powershell
docker compose down
```



Press `Ctrl+C` to exit the live log stream. To stop the containers while keeping database data and logs, run:

```powershell
cd 'D:\Book\SWE-2\project\eventTicketing\frontend'
npm.cmd ci
npm.cmd run dev
```

