# RouteFlow

A last-mile delivery operations platform for customer orders, configurable pricing, zone-aware routing, assignment, and tracking.

## Stack
Java 21, Spring Boot 3.4, Spring Web/Data JPA/Security/Mail, Hibernate, JWT, BCrypt, Maven, MySQL-compatible storage, React 19, Vite, and OpenAPI.

## Run locally
1. Install JDK 21, Maven, Node 20+, and optionally MySQL 8.
2. Copy `.env.example` to `.env` and set database values if using MySQL. Local startup defaults to the `dev` profile with seeded H2 demo data.
3. Run `cd backend; mvn spring-boot:run`.
4. Run `cd frontend; npm install; npm run dev`.
5. Open `http://localhost:5173`. Swagger is at `http://localhost:8080/swagger-ui/index.html`.

`docker compose up -d mysql` starts the database only; the application also works without Docker.

## Demo credentials
Admin: `admin@routeflow.dev` / `Admin@123`\nCustomer: `maya@routeflow.dev` / `Customer@123`\nAgent: `arjun.agent@routeflow.dev` / `Agent@123`.

The `dev` profile seeds 10 realistic orders, 3 zones, 6 areas, 4 agents, rate bands, COD rules, and valid immutable status histories. It is intentionally profile-gated and is not loaded in production.

## API
Auth: `POST /api/auth/register`, `POST /api/auth/login`. Pricing and customer orders: `POST /api/orders/calculate-charge`, `POST /api/orders`, `GET /api/orders/my-orders`, `GET /api/orders/{id}`, `GET /api/orders/{id}/tracking`. Admin configuration: `/api/admin/orders`, `/api/admin/zones`, `/api/admin/areas`, `/api/admin/rate-cards`, `/api/admin/cod-surcharges`, `/api/admin/agents`.

## Business rules
Zones are detected from configured area pincodes. Same zone is INTRA; different zones are INTER. Volumetric weight is dimensions divided by 5000, and billable weight is the greater of actual and volumetric. Rates and COD values are database records, never frontend values. Status history is append-only.

## Deployment
Deploy `backend` to Render or Railway with Java 21 and environment variables from `.env.example`; use a hosted MySQL-compatible URL. Deploy `frontend` to Vercel with the backend URL configured in the API client. Configure Spring Mail variables to enable status emails; mail is optional for local operation.

## Tests
Run backend tests with `cd backend; mvn test`. Build frontend with `cd frontend; npm run build`.
