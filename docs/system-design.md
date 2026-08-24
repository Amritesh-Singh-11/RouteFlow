# RouteFlow System Design

## Rate calculation engine
`PricingService` resolves each address to an active area by pincode, derives INTRA or INTER from the two zone records, then calculates volumetric weight as `L x W x H / 5000`. Billable weight is the maximum of actual and volumetric weight. An active database rate card is selected by order type, zone type, and inclusive weight range. COD surcharge is loaded separately and is zero for prepaid orders. Final order creation always recalculates this result server-side.

## Zone detection and database design
Areas are normalized under zones and map configured pincodes to a zone. Orders retain the resolved zones for auditability while addresses remain reusable domain records. Users, agents, rate cards, COD rules, orders, status histories, and delivery attempts are separate tables connected with foreign keys.

## Assignment and availability
An agent is assignable only when active and `AVAILABLE`. The operational model reserves an agent by setting them `BUSY` when an order is assigned. The planned assignment service ranks same-zone candidates first, then uses Haversine distance when both coordinates are present, with zone fallback when coordinates are absent.

## Lifecycle and immutable tracking
Orders follow explicit transitions: CREATED, ASSIGNED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, FAILED, RESCHEDULED, or CANCELLED. Every transition appends an `OrderStatusHistory` row with actor, timestamp, and remarks; historical rows are never edited or deleted. Administrative overrides append a clearly reasoned event.

## Failed delivery
A failed attempt records its agent, number, reason, and completion time. Rescheduling creates a new delivery attempt and a RESCHEDULED event, after which assignment runs again. Earlier attempt and history data remain available to customer support and the customer timeline.

## API architecture
The Spring Boot monolith uses controllers for transport, services for business rules, repositories for persistence, DTOs for API contracts, and a global exception handler. JWT bearer authentication maps users to CUSTOMER, DELIVERY_AGENT, or ADMIN authorities. Swagger UI is exposed at `/swagger-ui/index.html`.
