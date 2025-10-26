# Event-Driven E-Commerce System

A **Spring Boot modular monolith** implementing an event-driven e-commerce platform with internal async communication between modules. Handles user management, product catalog, cart, orders, payments, and inventory with ACID transactions within a single application.

## Features

- Modular monolith architecture for simplicity and maintainability  
- Event-driven communication using Kafka for async workflows  
- Order lifecycle management: PENDING → PAID → CONFIRMED → COMPLETED  
- Inventory reservation and payment processing with failure handling  
- REST APIs for user, product, cart, order, and inventory operations  
- Observability: metrics, logging, and distributed tracing  

## Tech Stack

- **Backend**: Spring Boot 3.x (Kotlin)  
- **Database**: Some form of SQL DB (not yet decided)  
- **Messaging**: Apache Kafka  
- **API**: REST (JSON)  

## Running the Application

1. Configure database and Kafka in `application.yml`  
2. Build:  
   ```bash
   ./gradlew build
   ```  
3. Run:  
   ```bash
   ./gradlew bootRun
   ```  

## References

- [Modular Monolith](https://www.kamilgrzybek.com/design/modular-monolith-primer/)  
- [ACID Transactions](https://www.databricks.com/glossary/acid-transactions)  
- [Kafka Documentation](https://kafka.apache.org/documentation/)
