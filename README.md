# ShopSphere – Product & Order Management REST API

ShopSphere is a Spring Boot REST API for managing products, inventory, and customer orders. It provides product management, stock tracking, order processing, request validation, exception handling, and interactive API documentation using Swagger UI.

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
- Check individual product stock.
- Place orders containing multiple products.
- Automatically reduce stock after successful orders.
- Prevent orders when stock is insufficient.
- Preserve product prices at the time of purchase.
- Cancel pending orders.
- Automatically restore product stock when an order is cancelled.
- Prevent cancellation of completed or already cancelled orders.
- Validate incoming API requests.
- Handle exceptions with structured JSON responses.
- Document APIs using Swagger UI.
- Test order business logic using JUnit and Mockito.

## Project Structure

```text
shopsphere/
├── src/
│   ├── main/
│   │   ├── java/com/shopsphere/shopsphere/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── ShopSphereApplication.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/
│       └── java/com/shopsphere/shopsphere/
│           ├── ShopsphereApplicationTests.java
│           └── service/
│               └── OrderServiceTest.java
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## Requirements

- JDK 25
- Maven (or the included Maven Wrapper)
- IntelliJ IDEA or another Java IDE

## Installation and Setup

### 1. Clone the repository

```bash
git clone https://github.com/hacker-rabby/ShopSphere.git
```

### 2. Navigate to the project directory

```bash
cd ShopSphere
```

### 3. Run the application

Using Maven Wrapper on Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

The application runs at:

`http://localhost:8080`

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
| PATCH | `/orders/{id}/cancel` | Cancel a pending order and restore stock |

**Order cancellation rule:** Only orders with `PENDING` status can be cancelled. Cancelling an order restores the quantities of its products to inventory.

## Example Requests

### Create Product

**POST** `/products`

```json
{
  "name": "Keyboard",
  "price": 1200.00,
  "stockQuantity": 25
}
```

### Place Order

**POST** `/orders`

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

### Cancel Order

**PATCH** `/orders/1/cancel`

No request body is required.

## API Documentation

ShopSphere uses Springdoc OpenAPI for interactive API documentation.

**Swagger UI:**

`http://localhost:8080/swagger-ui.html`

**OpenAPI JSON:**

`http://localhost:8080/v3/api-docs`

## Testing

Run all unit and application tests:

```powershell
.\mvnw.cmd clean test
```

### Testing Technologies

- JUnit 5
- Mockito
- MockitoExtension
- Spring Boot Test

### OrderService Test Scenarios

1. Successful order creation.
2. Insufficient stock handling.
3. Product not found handling.
4. Correct stock reduction after an order.
5. Successful order cancellation and stock restoration.
6. Cancellation of a non-existing order.
7. Prevention of cancelling completed orders.
8. Prevention of cancelling already cancelled orders.

**Latest test results:**

- OrderService tests: 8 passed.
- Application context tests: 1 passed.
- Total tests: 9 passed.
- Failures: 0.
- Errors: 0.

**Build status: SUCCESS**

## Database

The project currently uses an H2 in-memory database.

**H2 Console:**

`http://localhost:8080/h2-console`

**Database JDBC URL:**

```text
jdbc:h2:mem:shopsphere
```

Because this is an in-memory database, data is not preserved after the application stops.

## Future Improvements

- MySQL database integration.
- Authentication and authorization using Spring Security.
- Pagination and sorting.
- Frontend integration using React.
- Docker containerization and deployment.
- Integration testing with a persistent database.

## Author

**Md. Fazle Rabbi**

GitHub: https://github.com/hacker-rabby

Project Repository: https://github.com/hacker-rabby/ShopSphere
