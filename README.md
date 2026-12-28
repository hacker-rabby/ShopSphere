# ShopSphere – Product & Order Management REST API

ShopSphere is a Spring Boot REST API for managing products, inventory, and customer orders. It provides product management, stock tracking, order processing, request validation, and API documentation using Swagger UI.

## Technologies Used

- Java 25
- Spring Boot 4.0.11
- Spring Data JPA
- Hibernate
- H2 Database
- Maven
- JUnit 5
- Mockito
- Spring Validation
- Springdoc OpenAPI / Swagger UI

## Features

- Create and retrieve products.
- Track product stock quantities.
- Retrieve low-stock products.
- Place orders containing multiple products.
- Automatically reduce stock after successful orders.
- Prevent orders when stock is insufficient.
- Preserve product prices at the time of purchase.
- Validate incoming API requests.
- Handle exceptions with structured JSON responses.
- Document APIs using Swagger UI.
- Test order business logic using JUnit and Mockito.

## Project Structure

```text
src/
├── main/
│   ├── java/com/shopsphere/shopsphere/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   └── service/
│   └── resources/
│       └── application.yaml
└── test/
    └── java/com/shopsphere/shopsphere/
        └── service/
            └── OrderServiceTest.java
```

## Requirements

- JDK 25
- Maven (or the included Maven Wrapper)
- IntelliJ IDEA or another Java IDE

## Installation and Setup

Clone the repository:

```bash
git clone https://github.com/hacker-rabby/ShopSphere.git
```

Navigate to the project directory:

```bash
cd ShopSphere
```

Run the application using Maven Wrapper:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Endpoints

### Product APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/products` | Create a product |
| GET | `/products` | Retrieve all products |
| GET | `/products/{id}` | Retrieve a product by ID |
| GET | `/products/low-stock?threshold=5` | Retrieve low-stock products |
| GET | `/products/{id}/stock` | Retrieve product stock |

### Order APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/orders` | Place a new order |
| GET | `/orders/{id}` | Retrieve order details |

## Example Requests

### Create Product

```json
{
  "name": "Keyboard",
  "price": 1200.00,
  "stockQuantity": 25
}
```

### Place Order

```json
{
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

## API Documentation

ShopSphere uses Springdoc OpenAPI for interactive API documentation.

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

## Testing

Run all unit and application tests:

```powershell
.\mvnw.cmd clean test
```

OrderService unit tests use:

- JUnit 5
- Mockito
- MockitoExtension

Test scenarios include:

1. Successful order creation.
2. Insufficient stock handling.
3. Product not found handling.
4. Correct stock reduction after an order.

## Database

The project currently uses an H2 in-memory database.

H2 Console:

```text
http://localhost:8080/h2-console
```

Database JDBC URL:

```text
jdbc:h2:mem:shopsphere
```

Because this is an in-memory database, data is not preserved after the application stops.

## Future Improvements

- MySQL database integration.
- Order cancellation and stock restoration.
- Authentication and authorization.
- Pagination and sorting.
- Frontend integration using React.
- Docker deployment.

## Author

**Md. Fazle Rabbi**

GitHub: https://github.com/hacker-rabby

Project: https://github.com/hacker-rabby/ShopSphere