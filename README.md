# TradeFlow OMS (Order Management System)

TradeFlow OMS is a production-quality enterprise trading demonstration system built using **Java 21**, **Spring Boot 3.x**, and the **FIX Protocol (QuickFIX/J)**. It provides user authentication, trading order lifecycles, execution capturing, and dynamic dashboard metrics over WebSockets.

To make this demo completely self-contained and ready to run out of the box, it initializes **two concurrent QuickFIX/J sessions** inside the same application:
1. **OMS Initiator Session**: The client engine (OMS) that creates and sends orders.
2. **Mock Exchange Acceptor Session**: A simulated exchange matching engine that processes orders, applies validations, and generates execution fills or rejections.

---

## Technical Stack
* **Language & Build**: Java 21, Maven
* **Core Framework**: Spring Boot 3.3.1, Spring Security (JWT, BCrypt), Spring Data JPA
* **Protocol Engines**: QuickFIX/J (v2.3.1) for FIX 4.4 messaging, Spring WebSocket (STOMP broker)
* **Database & Migration**: PostgreSQL 16, Hibernate, Flyway Migrations
* **Utilities**: Lombok, MapStruct (Compile-time Object Mapping), Jakarta Validation
* **API Documentation**: Springdoc OpenAPI / Swagger UI
* **Dockerization**: Docker, Multi-Stage Dockerfile, Docker Compose
* **Testing**: JUnit 5, Mockito

---

## Core System Architecture

The application follows **Clean Architecture** patterns:
`Controller` ➔ `Service` ➔ `Repository` ➔ `Database`. The FIX engine layers are decoupled into a dedicated `fix` module.

```
                  ┌──────────────────────────────────────────────┐
                  │                 REST API Client              │
                  └──────────────┬───────────────────────────────┘
                                 │ HTTP / JSON
                                 ▼
                  ┌──────────────────────────────────────────────┐
                  │            Order & Auth Controllers          │
                  └──────────────┬───────────────────────────────┘
                                 │
                                 ▼
                  ┌──────────────────────────────────────────────┐
                  │                 Service Layer                │
                  └──────┬───────────────┬───────────────┬───────┘
                         │               │               │
                         ▼               ▼               ▼
                  ┌────────────┐   ┌────────────┐  ┌────────────┐
                  │ Repository │   │ WebSocket  │  │   FIX      │
                  │   (JPA)    │   │  Service   │  │  Engine    │
                  └─────┬──────┘   └─────┬──────┘  └─────┬──────┘
                        │                │               │
                        ▼                ▼               ▼
                  ┌────────────┐   ┌────────────┐  ┌────────────┐
                  │ PostgreSQL │   │ WebSocket  │  │ QuickFIX/J │
                  │  Database  │   │  Clients   │  │ Initiator  │
                  └────────────┘   └────────────┘  └─────┬──────┘
                                                         │ FIX 4.4 (Port 9876)
                                                         ▼
                                                   ┌────────────┐
                                                   │ QuickFIX/J │
                                                   │  Acceptor  │
                                                   │ (Simulator)│
                                                   └────────────┘
```

---

## FIX Message Formats & Tag Mapping

The system communicates over standard **FIX 4.4**. Below are the key tags and values mapped by `FixMessageBuilder` and `FixMessageParser`:

### 1. New Order Single (35=D)
Sent from OMS Initiator to Mock Exchange Acceptor.
* `Tag 11` (ClOrdID): Unique client identifier (e.g. `CLORD-XYZ123`)
* `Tag 21` (HandlInst): `1` (Automated execution)
* `Tag 38` (OrderQty): Number of shares (e.g. `150`)
* `Tag 40` (OrdType): `1` for Market, `2` for Limit
* `Tag 44` (Price): Purchase/sale price (omitted for Market orders)
* `Tag 54` (Side): `1` for Buy, `2` for Sell
* `Tag 55` (Symbol): Ticker symbol (e.g. `AAPL`)
* `Tag 60` (TransactTime): UTC Timestamp

### 2. Execution Report (35=8)
Returned by the Mock Exchange Acceptor.
* `Tag 37` (OrderID): Unique exchange order ID
* `Tag 11` (ClOrdID): Associated client order ID
* `Tag 17` (ExecID): Unique transaction ID
* `Tag 150` (ExecType): `0` (New), `4` (Canceled), `8` (Rejected), `F` (Trade fill)
* `Tag 39` (OrdStatus): `0` (New), `1` (Partially Filled), `2` (Filled), `4` (Canceled), `8` (Rejected)
* `Tag 54` (Side): Matches original order side
* `Tag 55` (Symbol): Matches original symbol
* `Tag 14` (CumQty): Mapped as Executed Quantity
* `Tag 151` (LeavesQty): Remaining Quantity
* `Tag 6` (AvgPx): Average execution price

### 3. Order Cancel Request (35=F)
Sent by OMS to pull/cancel active orders.
* `Tag 41` (OrigClOrdID): Original `ClOrdID` of the order to pull
* `Tag 11` (ClOrdID): Unique identifier of the cancel request
* `Tag 54` (Side): Matches original side
* `Tag 55` (Symbol): Matches original symbol
* `Tag 38` (OrderQty): Matches original quantity

---

## Quick Start Setup (Run with Docker)

Make sure you have **Docker** and **Docker Compose** installed.

### 1. Start Services
From the root directory containing `docker-compose.yml`, run:
```bash
docker-compose up --build
```
This command builds the Spring Boot application image, downloads PostgreSQL, executes Flyway migrations, and configures both local TCP ports.

### 2. Verify Session Connection
Once booted, watch the console logs. You should see the standard QuickFIX/J session logon negotiation handshake:
```text
tradeflow-oms-app | 2026-07-15 08:12:00.123 [main] INFO  com.tradeflow.oms.fix.FixEngineManager - Starting Exchange Simulator Acceptor (Port 9876)...
tradeflow-oms-app | 2026-07-15 08:12:01.240 [main] INFO  com.tradeflow.oms.fix.FixEngineManager - Starting OMS Initiator (Connecting to Port 9876)...
tradeflow-oms-app | 2026-07-15 08:12:01.350 [QFJ Message Processor] INFO  quickfix.Session - Session FIX.4.4:OMS_INITIATOR->EXCHANGE_SIMULATOR logon success!
```
The session status is automatically saved inside the `fix_sessions` table in the database.

---

## Local Development (Run without Docker)

If running locally on your workstation, make sure **Java 21** and **PostgreSQL** are installed.

1. Configure PostgreSQL connection properties inside [application.yml](file:///d:/Users/HP/OneDrive/Desktop/shivsena-radhangari-assembly/tradeflow-oms/src/main/resources/application.yml).
2. Run clean build:
   ```bash
   mvn clean install
   ```
3. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```

---

## Pre-Loaded Database Credentials
Flyway migrations (`V2__insert_default_data.sql`) pre-load three accounts for testing:

| Username | Password | Role | Access Level |
| :--- | :--- | :--- | :--- |
| **admin** | `password` | `ADMIN` | Full CRUD access to user accounts, trading operations, and reporting. |
| **trader** | `password` | `TRADER` | Submit orders, cancel orders, view system logs. Restricted from users CRUD. |
| **viewer** | `password` | `VIEWER` | Read-only access to orders, executions, and dashboard. Cannot trade. |

---

## REST API Reference

All requests (excluding registration/login) require a JWT Bearer header: `Authorization: Bearer <TOKEN>`.

### Authentication
* `POST /api/v1/auth/register` (Public) - Create user. Default role is `TRADER` if none specified.
* `POST /api/v1/auth/login` (Public) - Verify credentials. Returns access JWT and UUID Refresh Token.
* `POST /api/v1/auth/refresh` (Public) - Exchange a refresh token for a new access token.
* `GET /api/v1/auth/profile` (Authenticated) - Fetch attributes of the currently logged-in user.

### Trading Module
* `POST /api/v1/orders` (`ADMIN`, `TRADER`) - Places a new limit/market order.
* `POST /api/v1/orders/{id}/cancel` (`ADMIN`, `TRADER`) - Cancels an active order by database ID.
* `GET /api/v1/orders` (`ADMIN`, `TRADER`, `VIEWER`) - Retrieves all orders. Supports optional query filters: `symbol`, `side`, `status`, and `traderName`.
* `GET /api/v1/orders/{id}` (`ADMIN`, `TRADER`, `VIEWER`) - Retrieves details for a specific order.
* `PUT /api/v1/orders/{id}` (`ADMIN`, `TRADER`) - Modifies details for a pending/new order.
* `DELETE /api/v1/orders/{id}` (`ADMIN`) - Removes an order record from the database.
* `GET /api/v1/orders/status` (`ADMIN`, `TRADER`, `VIEWER`) - Lists all valid lifecycle statuses.

### Execution Reports
* `GET /api/v1/executions` (`ADMIN`, `TRADER`, `VIEWER`) - Lists all historical executions.
* `GET /api/v1/executions/order/{orderId}` (`ADMIN`, `TRADER`, `VIEWER`) - Retrieves execution fills for a specific order.

### Dashboard
* `GET /api/v1/dashboard` (`ADMIN`, `TRADER`, `VIEWER`) - Retrieves metrics summaries (sessions, sent/filled volumes, daily volume stats, and 10 recent executions).

---

## Swagger OpenAPI Docs
* **Swagger UI Page**: `http://localhost:8080/swagger-ui.html`
* **OpenAPI Specs**: `http://localhost:8080/v3/api-docs`

To interact with secured endpoints, copy your login JWT `accessToken` payload, click the **Authorize** lock button in the upper right corner, paste the token, and click authenticate.

---

## Live Updates (WebSockets)

WebSocket endpoints are exposed at `ws://localhost:8080/ws`.

Clients can subscribe to topics for real-time broadcasts:
* **Order Status updates**: `/topic/orders`
* **Dashboard statistics**: `/topic/dashboard` (broadcasts a compiled summary of system metrics automatically every 5 seconds)

---

## Verification & testing
You can execute standard tests using:
```bash
mvn test
```
* `FixMessageBuilderTest` verifies programmatic creation of standard FIX messages.
* `OrderServiceTest` uses mock contexts to confirm service execution, database persistence, and message transmissions.
