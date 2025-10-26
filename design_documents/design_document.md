# Event-Driven E-Commerce System - Design Document

## 1. Overview

This document outlines the design of an event-driven e-commerce system built as a Spring Boot Monolith. The system handles the complete order lifecycle from cart management through payment processing and inventory reservation using internal event-driven patterns.

### 1.1 System Goals

- **Simplicity**: Single deployable application with clear module boundaries
- **Maintainability**: Modular architecture with well-defined boundaries
- **Consistency**: Eventual consistency through event-driven patterns
- **Performance**: Reduced network latency through in-process communication

### 1.2 Requirements

#### 1.2.1 Functional Requirements

**User Management**
- FR1: Users must be able to register and create accounts
- FR2: Users must be able to authenticate using email/password
- FR3: Users must be able to view their profiles

**Product Catalog**
- FR4: Users must be able to browse all available products
- FR5: Users must be able to search products by name or category
- FR6: Users must be able to view detailed product information including price and stock status

**Shopping Cart**
- FR7: Users must be able to add products to their shopping cart
- FR8: Users must be able to update quantities or remove items from cart
- FR9: Users must be able to view their current cart contents

**Order Processing**
- FR10: System must validate stock availability before accepting orders
- FR11: System must process payments through payment gateway
- FR12: System must reserve inventory for confirmed orders
- FR13: Users must be able to view their order history and status
- FR14: System must automatically cancel orders when payment fails
- FR15: System must release reserved inventory for cancelled orders

**Inventory Management**
- FR16: System must track real-time inventory levels
- FR17: System must prevent overselling by reserving stock during checkout
- FR18: System must release reserved stock after timeout or order cancellation

#### 1.2.2 Non-Functional Requirements

**Performance**
- NFR1: API response time for product browsing must be < 200ms (p95)
- NFR2: Order placement must complete within 3 seconds (p95)
- NFR3: System must support 1000 concurrent users
- NFR4: System must handle 100 orders per second at peak load

**Availability**
- NFR5: System uptime must be 99.9% (excluding planned maintenance)
- NFR6: Services must gracefully handle downstream failures
- NFR7: System must support zero-downtime deployments

**Scalability**
- NFR8: Application must scale horizontally behind a load balancer
- NFR9: Database must support read replicas for read-heavy operations
- NFR10: Async processing must handle background tasks efficiently

**Security**
- NFR11: All API communications must use HTTPS/TLS
- NFR12: User passwords must be hashed using bcrypt
- NFR13: Payment information must comply with PCI-DSS standards
- NFR14: API must implement rate limiting to prevent abuse

**Reliability**
- NFR15: Async task processing must be reliable and retryable
- NFR16: Database transactions must maintain ACID properties
- NFR17: System must provide eventual consistency for async operations

**Maintainability**
- NFR18: Modules must be loosely coupled with clear boundaries
- NFR19: Application must expose health check endpoints
- NFR20: System must provide structured logging with correlation IDs
- NFR21: API must be versioned to support backward compatibility

**Observability**
- NFR22: System must provide metrics for monitoring (latency, error rate, throughput)
- NFR23: Distributed tracing must be available for debugging
- NFR24: Business metrics must be tracked (orders completed, revenue, conversion rate)

### 1.3 Technology Stack

- **Backend Framework**: Spring Boot 3.x (Kotlin)
- **Async Processing**: Spring Events / Kafka
- **Database**: SQL-based (PostgreSQL/MySQL)
- **API Protocol**: REST (HTTP/JSON)

---

## 2. System Architecture

### 2.1 Monolithic Architecture

The application is organized into modules with clear boundaries:

```
ecommerce-application/
├── api/                    # REST controllers and DTOs
├── domain/                 # Domain models and business logic
│   ├── user/
│   ├── product/
│   ├── cart/
│   ├── order/
│   ├── payment/
│   └── inventory/
├── application/            # Application services and orchestration
├── infrastructure/         # Database, messaging, external integrations
└── config/                 # Configuration and security
```

### 2.2 Module Breakdown

| Module | Responsibility |
|--------|---------------|
| **User Module** | Authentication, user profile management |
| **Product Module** | Product catalog, pricing, details |
| **Cart Module** | Shopping cart CRUD operations |
| **Order Module** | Order orchestration and state management |
| **Payment Module** | Payment processing, refunds |
| **Inventory Module** | Stock management, reservations |

### 2.3 Layered Architecture

```
┌─────────────────────────────────────────┐
│         REST Controllers (API)          │
├─────────────────────────────────────────┤
│      Application Services Layer         │
│   (Orchestration & Business Logic)      │
├─────────────────────────────────────────┤
│         Domain Services Layer           │
│      (Core Business Rules)              │
├─────────────────────────────────────────┤
│      Repository Layer (Data Access)     │
├─────────────────────────────────────────┤
│            Database                     │
└─────────────────────────────────────────┘
```

---

## 3. Event-Driven Communication

### 3.1 Internal Event Architecture

**Technology**: Apache Kafka 

**Key Characteristics**:
- Pub/Sub messaging pattern
- Event persistence and replay capability
- Partitioning for parallel processing
- At-least-once delivery guarantee

### 3.2 Event Catalog

#### Events Published

| Module | Event Name | Payload | Description |
|---------|-----------|---------|-------------|
| Order Module | `OrderCreated` | `orderId`, `userId`, `items[]`, `totalAmount` | New order placed |
| Order Module | `OrderPaid` | `orderId`, `paymentId` | Payment confirmed |
| Order Module | `OrderCancelled` | `orderId`, `reason` | Order cancelled |
| Payment Module | `PaymentSucceeded` | `orderId`, `paymentId`, `amount` | Payment successful |
| Payment Module | `PaymentFailed` | `orderId`, `reason` | Payment failed |
| Payment Module | `RefundInitiated` | `orderId`, `refundId`, `amount` | Refund started |
| Inventory Module | `StockReserved` | `orderId`, `items[]` | Stock reserved |
| Inventory Module | `StockReleased` | `orderId`, `items[]` | Stock released |

#### Event Listeners

| Module | Listens To | Action |
|---------|----------|--------|
| Payment Module | `OrderCreated` | Process payment |
| Inventory Module | `OrderCreated` | Reserve stock |
| Inventory Module | `OrderCancelled` | Release stock |
| Order Module | `PaymentSucceeded` | Update payment status |
| Order Module | `StockReserved` | Update inventory status, confirm order |

---

## 4. API Specifications

### 4.1 REST Endpoints

#### User API

```
POST   /api/users/register
POST   /api/users/login
GET    /api/users/profile
PUT    /api/users/profile
```

#### Product API

```
GET    /api/products
GET    /api/products/{id}
GET    /api/products/search?q={query}
GET    /api/categories
```

#### Cart API

```
GET    /api/cart
POST   /api/cart/items
PUT    /api/cart/items/{itemId}
DELETE /api/cart/items/{itemId}
DELETE /api/cart
```

#### Order API

```
POST   /api/checkout
GET    /api/orders
GET    /api/orders/{orderId}
```

#### Inventory API

```
POST   /api/inventory/check
GET    /api/inventory/{productId}
```

### 4.2 Inter-Service Communication

Modules communicate via:
1. **Kafka Events** (async): Primary communication method
2. **Direct HTTP Updates** (sync): Payment/Inventory → Order Service for status updates

---

## 5. Order Flow

### 5.1 Successful Order Flow

```
1. Client → OrderController: POST /api/checkout
2. OrderService → CartService: getCart(userId)
3. OrderService → InventoryService: checkStock(items)
4. OrderService: Create Order (PENDING)
5. OrderService → Event Bus: Publish OrderCreated
6. Payment Service: Consume OrderCreated → Process Payment
7. Payment Service → Order Service: Direct Update (PAID)
8. Inventory Service: Consume OrderCreated → Reserve Stock
9. Inventory Service → Order Service: Direct Update (RESERVED)
10. Order Service: Check PAID + RESERVED → Status = CONFIRMED
11. Client → OrderController: GET /api/orders/{orderId} → CONFIRMED
```

### 5.2 Payment Failure Flow

```
1-5. Same as success flow
6. Payment Service: Consume OrderCreated → Payment Declined
7. Payment Service → Order Service: Direct Update (PAYMENT_FAILED)
8. Order Service → Event Bus: Publish OrderCancelled
9. Inventory Service: Consume OrderCancelled → Release Stock
10. Client checks order → Status: PAYMENT_FAILED
```

### 5.3 Stock Unavailable Flow

```
1. Client → OrderController: POST /api/checkout
2. OrderService → CartService: getCart(userId)
3. OrderService → InventoryService: checkStock(items)
4. InventoryService: Stock unavailable
5. OrderController → Client: 400 Insufficient stock
```

---

## 6. Data Models

### 6.1 Database Schema

```sql
-- Users table
CREATE TABLE users (
    user_id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Products table
CREATE TABLE products (
    product_id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Cart table
CREATE TABLE carts (
    cart_id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(user_id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Cart Items table
CREATE TABLE cart_items (
    cart_item_id UUID PRIMARY KEY,
    cart_id UUID REFERENCES carts(cart_id),
    product_id UUID REFERENCES products(product_id),
    quantity INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Orders table
CREATE TABLE orders (
    order_id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    payment_status VARCHAR(50),
    inventory_status VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Order Items table
CREATE TABLE order_items (
    item_id UUID PRIMARY KEY,
    order_id UUID REFERENCES orders(order_id),
    product_id UUID NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Order Status History
CREATE TABLE order_status_history (
    history_id UUID PRIMARY KEY,
    order_id UUID REFERENCES orders(order_id),
    previous_status VARCHAR(50),
    new_status VARCHAR(50),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    reason TEXT
);

-- Payments table
CREATE TABLE payments (
    payment_id UUID PRIMARY KEY,
    order_id UUID REFERENCES orders(order_id),
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    payment_method VARCHAR(50),
    transaction_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Inventory table
CREATE TABLE inventory (
    inventory_id UUID PRIMARY KEY,
    product_id UUID REFERENCES products(product_id) UNIQUE,
    available_quantity INT NOT NULL,
    reserved_quantity INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Stock Reservations table
CREATE TABLE stock_reservations (
    reservation_id UUID PRIMARY KEY,
    order_id UUID REFERENCES orders(order_id),
    product_id UUID REFERENCES products(product_id),
    quantity INT NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP
);
```

### 6.2 Order Status States

| Status | Description | Terminal State |
|--------|-------------|----------------|
| `PENDING` | Order created, awaiting payment/inventory | No |
| `PAID` | Payment successful | No |
| `CONFIRMED` | Payment + inventory both confirmed | No |
| `COMPLETED` | Order fulfilled | Yes |
| `PAYMENT_FAILED` | Payment declined | Yes |
| `CANCELLED` | Order cancelled | Yes |
| `MANUAL_REVIEW` | Order failed unexpectedly | No |

---

## 7. Key Design Decisions

### 7.1 Monolithic Architecture

**Decision**: Build as a single Spring Boot application.

**Rationale**:
- Simpler development and deployment
- Reduced operational complexity
- ACID transactions across modules
- Lower latency (no network calls)

**Trade-offs**:
- All modules scale together
- Single point of failure
- Requires discipline to maintain module boundaries

### 7.2 Event-Driven Within Monolith

**Decision**: Use Kafka for asynchronous communication between modules.

**Rationale**:
- Decouples modules
- Enables async processing
- Provides audit trail through event log
- Supports event replay for debugging

**Trade-offs**:
- Eventual consistency (more efficient, but more complex to implement)
- Increased system complexity
- Requires careful event schema management

### 7.3 Early Stock Validation

**Decision**: Check inventory availability during checkout before creating order.

**Rationale**:
- Prevents wasted payment processing
- Better user experience (immediate feedback)
- Reduces compensating transactions

**Trade-offs**:
- Race condition possible (stock taken between check and reservation)
- Additional synchronous call during checkout

### 7.4 Order State Machine

**Decision**: Order Service maintains payment_status and inventory_status separately.

**Rationale**:
- Clear visibility into which step failed
- Easier debugging and customer support
- Supports partial completion scenarios

---

## 8. Error Handling & Resilience

### 8.1 Retry Mechanisms

- **Kafka Consumer**: Automatic retry with configurable backoff strategy
- **Database Transactions**: Optimistic locking for concurrent updates

### 8.2 Compensation Logic

When failures occur, services implement compensating transactions:
- **Payment Failure**: Order status updated to PAYMENT_FAILED
- **Stock Unavailable**: Order cancelled, refund initiated if payment succeeded
- **Service Timeout**: Order marked for manual review

---

## 9. Monitoring & Observability

### 9.1 Metrics to Track

- **API Gateway**: Request rate, latency, error rate
- **Order Service**: Orders created, confirmed, failed
- **Payment Service**: Payment success rate, processing time
- **Inventory Service**: Stock reservation success rate
- **Kafka**: Consumer lag, message throughput

### 9.2 Logging Strategy

- Structured JSON logs
- Correlation ID propagation across services
- Log levels: ERROR (user-facing issues), WARN (retryable), INFO (business events)

### 9.3 Distributed Tracing

- Use OpenTelemetry or similar
- Trace complete order lifecycle across services

---

## 10. Security Considerations

### 10.1 Authentication & Authorization

- JWT-based authentication at API Gateway
- Service-to-service authentication via mutual TLS or API keys
- Role-based access control (RBAC)

### 10.2 Data Protection

- Encrypt sensitive data at rest (PII, payment info)
- TLS for all network communication

### 10.3 Event Security

- Kafka ACLs to restrict topic access
- Event payload encryption for sensitive data
- Audit logging for all events

---

## 11. Testing Strategy

### 11.1 Unit Tests

- Service layer business logic
- Event serialization/deserialization
- State machine transitions

### 11.2 Integration Tests

- API endpoint testing
- Kafka producer/consumer tests
- Database interaction tests

### 11.3 End-to-End Tests

- Complete order flow (happy path)
- Payment failure scenarios
- Stock unavailability scenarios
- Concurrent order processing

### 11.4 Contract Testing

- API contract tests between Gateway and services
- Event schema validation tests

---

## 12. Future Enhancements

1. **Notification Service**: Email/SMS notifications for order updates
2. **Analytics Service**: Real-time dashboards and reporting
3. **Recommendation Engine**: Personalized product recommendations
4. **Saga Pattern**: Implement distributed transactions for complex workflows
5. **CQRS**: Separate read/write models for Order Service
6. **GraphQL Gateway**: For flexible client data fetching

---

## 13. Appendix

### 13.1 Glossary

- **Event Sourcing**: Storing state as sequence of events
- **CQRS**: Command Query Responsibility Segregation
- **Saga**: Distributed transaction pattern

### 13.2 References

- [Kafka Documentation](https://kafka.apache.org/documentation/)
- [Spring Boot Best Practices](https://spring.io/guides)
- [Modular Monolith](https://www.kamilgrzybek.com/design/modular-monolith-primer/)
- [ACID Transactions](https://www.databricks.com/glossary/acid-transactions)

---

**Document Version**: 1.0  
**Last Updated**: October 24, 2025  
**Status**: Draft
