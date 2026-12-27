# ShopSphere – Product Inventory & Order Management System

ShopSphere is a RESTful backend application developed using Java and Spring Boot. It provides APIs for managing products, tracking stock, and processing customer orders.

## Features

### Product Management
- Create products.
- Retrieve all products.
- Retrieve products by ID.
- Find low-stock products.
- Validate product information.

### Order Management
- Place orders containing multiple products.
- Automatically decrease stock after successful orders.
- Reject orders when stock is insufficient.
- Support multiple order items.
- Preserve product prices at the time of purchase.
- Retrieve order details.
- Maintain order status.

### Additional Features
- RESTful API architecture.
- Spring Data JPA and Hibernate.
- H2 in-memory database.
- Bean Validation.
- Global exception handling.
- Transaction management.

## Technologies

- Java 25
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- H2 Database
- Jakarta Validation
- Maven
- Postman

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
├── .mvn/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites
- JDK 25
- IntelliJ IDEA
- Maven
- Postman (for API testing)

### Clone Repository

```bash
git clone https://github.com/hacker-rabby/ShopSphere.git
cd ShopSphere
```

### Run Application

Windows Command Prompt:

```cmd
mvnw.cmd spring-boot:run
```

Or run `ShopSphereApplication.java` directly from IntelliJ IDEA.

Application URL:

```text
http://localhost:8080
```

## REST API Endpoints

### Product APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/products` | Create product |
| GET | `/products` | Retrieve all products |
| GET | `/products/{id}` | Retrieve product by ID |
| GET | `/products/low-stock?threshold=5` | Retrieve low-stock products |

### Order APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/orders` | Place an order |
| GET | `/orders/{id}` | Retrieve order by ID |

## API Examples

### Create Product

**POST** `/products`

```json
{
  "name": "Laptop",
  "price": 75000.00,
  "stockQuantity": 10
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
    },
    {
      "productId": 2,
      "quantity": 3
    }
  ]
}
```

## Database

Currently, ShopSphere uses an H2 in-memory database.

H2 Console:

```text
http://localhost:8080/h2-console
```

JDBC URL:

```text
jdbc:h2:mem:shopsphere
```

Username: `sa`

Password: Leave empty.

**Note:** Data is not retained after application shutdown because the current database is in-memory.

## Error Handling

The application handles:
- Product not found.
- Order not found.
- Insufficient stock.
- Invalid request data.
- Invalid order quantities.

## Future Improvements

- Product update and delete operations.
- Order cancellation and stock restoration.
- Automated integration testing.
- MySQL database integration.
- Spring Security and authentication.
- React frontend integration.

## Author

**Md Fazle Rabby**

GitHub: https://github.com/hacker-rabby
