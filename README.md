# Software Testing (CSE 731) Project -> E-Commerce Order Processing System Testing

**GitHub Repository**: [https://github.com/IMT2022124/STProject_IMT2022122_IMT2022124](https://github.com/IMT2022124/STProject_IMT2022122_IMT2022124)

## Project Overview

This project demonstrates **Mutation Testing** using PIT (Pitest) on a Java-based E-Commerce Order Processing System.

### Source Code Description

The Java based E-Commerce Order Processing System simulates an online shopping backend with the following components:

**Domain Model Layer**:
- **Product.java**: Manages product catalog with pricing, stock quantity, weight, and discount rates. Includes low-stock detection and inventory validation logic with multiple conditional branches for testing.
- **Customer.java**: Implements customer management with loyalty tier system (REGULAR, SILVER, GOLD, PLATINUM) based on points thresholds (1000, 5000, 10000). Features balance management, loyalty point redemption, and automatic tier upgrades.
- **Order.java**: Handles order lifecycle with status transitions (PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED/CANCELLED/REFUNDED). Manages order items, pricing calculations, shipping costs, and payment tracking with complex state validation.

**Service Layer**:
- **InventoryService.java**: Stock management with product catalog, inventory operations (add/remove/reserve/release), low stock alerts, and concurrent order handling with proper rollback mechanisms.
- **PaymentService.java**: Payment processing supporting 5 payment methods (CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI, COD) with method-specific limits, balance validation, and transaction recording.
- **OrderService.java**: Orchestrates complete order workflow integrating inventory and payment services. Implements transactional-like behavior with stock reservation, payment processing, loyalty point calculation, and comprehensive rollback on failures.

## Team Information

**Team Members:**
- IMT2022124 - Ishan Singh
- IMT2022122 - Vansh Sinha

**Individual Contributions:**
- **Ishan Singh (IMT2022124)**: 
  - Service layer implementation (InventoryService, PaymentService, OrderService) [AI Assisted]
  - Service layer tests (InventoryServiceTest, PaymentServiceTest, OrderServiceIntegrationTest)
  
- **Vansh Sinha (IMT2022122)**:
  - Domain model implementation (Product, Customer, Order) [AI Assisted]
  - Model tests (ProductTest, CustomerTest, OrderTest)

**Collective Contributions:**
- PIT configuration and Maven setup
- Documentation (README, screenshots, mutation reports)
- Test optimization

**AI Tools Used**: Claude Sonnet 4.5 was used for **Source code implementation**: Due to time constraints and our focus on the testing aspects of the project, we used AI assistance to generate the E-Commerce Order Processing System source code (domain models and service layer implementation)


## Project Structure

```
Project/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── ecommerce/
│   │               ├── model/              # Domain entities
│   │               │   ├── Product.java    # Product with inventory management
│   │               │   ├── Customer.java   # Customer with loyalty tiers
│   │               │   └── Order.java      # Order with status management
│   │               └── service/            # Business services
│   │                   ├── InventoryService.java
│   │                   ├── PaymentService.java
│   │                   └── OrderService.java
│   └── test/
│       └── java/
│           └── com/
│               └── ecommerce/
│                   ├── model/              # Model unit tests
│                   │   ├── ProductTest.java (27 tests)
│                   │   ├── CustomerTest.java (26 tests)
│                   │   └── OrderTest.java (38 tests)
│                   └── service/            # Service tests
│                       ├── InventoryServiceTest.java (52 tests)
│                       ├── PaymentServiceTest.java (39 tests)
│                       └── OrderServiceIntegrationTest.java (47 tests)
├── Screenshots/                            # Test execution screenshots
│   ├── maven-test.png
│   ├── maven-pit-run.png
│   ├── pit-results-overall.png
│   ├── pit-results-model.png
│   └── pit-results-service.png
├── pom.xml                                 # Maven configuration with PIT plugin
├── README.md                               # This file
└── target/
    └── pit-reports/                        # Mutation testing reports
        └── index.html                      # Main report (open in browser)
```

## Mutation Operators Used

### Unit-Level Operators:
1. **CONDITIONALS_BOUNDARY** (39 mutations, 79% killed)
   - Changes `<` to `<=`, `>` to `>=` or vice versa
   - Tests boundary conditions in loyalty tiers, stock levels, discount thresholds
   
2. **NEGATE_CONDITIONALS** (133 mutations, 95% killed)
   - Negates boolean conditions (`==` to `!=`, `<` to `>=`, etc.)
   - Validates logic correctness in payment processing, order status
   
3. **MATH** (9 mutations, 100% killed)
   - Changes arithmetic operators (`+` to `-`, `*` to `/`, etc.)
   - Tests calculations in pricing, discounts, loyalty points
   
4. **INCREMENTS** (3 mutations, 100% killed)
   - Changes `++` to `--`, `+=` to `-=`
   - Validates counter logic in inventory operations
   
5. **INVERT_NEGS** (implicitly covered)
   - Inverts negative numbers
   - Tests edge cases with negative values

### Integration-Level Operators:
6. **VOID_METHOD_CALLS** (33 mutations, 85% killed)
   - Removes void method calls
   - Tests side effects like inventory updates, status changes
   
7. **NON_VOID_METHOD_CALLS** (243 mutations, 92% killed)
   - Removes return value method calls
   - Validates complex integration between services
   
8. **CONSTRUCTOR_CALLS** (46 mutations, 89% killed)
   - Removes constructor calls
   - Tests object initialization and exception handling

## Test Design Strategy

### 1. Boundary Value Testing
- Loyalty tier thresholds (1000, 5000, 10000 points)
- Stock levels (0, 1, low stock threshold)
- Payment limits (credit card: 10000, net banking: 50000)
- Shipping weight brackets (1kg, 5kg, 10kg)

### 2. Equivalence Class Partitioning
- Customer types: REGULAR, SILVER, GOLD, PLATINUM
- Order status: PENDING → CONFIRMED → SHIPPED → DELIVERED
- Payment methods: CREDIT_CARD, DEBIT_CARD, NET_BANKING, UPI, COD
- Product availability: IN_STOCK, OUT_OF_STOCK

### 3. Integration Testing
- Service coupling: OrderService → InventoryService + PaymentService
- Transaction-like behavior: Stock reservation + payment + loyalty points
- Concurrent orders handling with shared inventory

## Building and Running

### Prerequisites
- Java 11 or higher
- Maven 3.x

### Compile and Run Tests
```bash
# Clean and compile
mvn clean compile

# Run all tests
mvn test

# Output: Tests run: 229, Failures: 0, Errors: 0, Skipped: 0
```

### Run Mutation Testing
```bash
# Execute PIT mutation analysis
mvn org.pitest:pitest-maven:mutationCoverage

# Or using the plugin goal
mvn test pitest:mutationCoverage
```

### View Mutation Report
```bash
# Open in browser
firefox target/pit-reports/index.html
# or
google-chrome target/pit-reports/index.html
# or
xdg-open target/pit-reports/index.html
```

## Mutation Testing Results

### Overall Statistics
- **Total Mutations Generated**: 506
- **Mutations Killed**: 471 (93%)
- **Mutations Survived**: 33 (7%)
- **No Coverage**: 2 (<1%)
- **Line Coverage**: 86% (483/561 lines)
- **Test Strength**: 93%

### Mutation Breakdown by Operator

| Mutation Operator | Generated | Killed | Kill Rate | Survived | No Coverage |
|-------------------|-----------|--------|-----------|----------|-------------|
| ConditionalsBoundary | 39 | 31 | 79% | 8 | 0 |
| Increments | 3 | 3 | 100% | 0 | 0 |
| VoidMethodCalls | 33 | 28 | 85% | 3 | 2 |
| Math | 9 | 9 | 100% | 0 | 0 |
| ConstructorCalls | 45 | 43 | 96% | 2 | 0 |
| NegateConditionals | 133 | 132 | 99% | 1 | 0 |
| NonVoidMethodCalls | 244 | 225 | 92% | 19 | 0 |


## Screenshots

The following screenshots are included in the `Screenshots/` directory:

1. **maven-test.png** - JUnit test execution results (229 tests, 0 failures)
![alt text](Screenshots/maven-test.png)
2. **maven-pit-run.png** - PIT mutation testing execution output
![alt text](Screenshots/maven-pit-run.png)
3. **pit-results-overall.png** - Overall mutation coverage report (93% score)
![alt text](Screenshots/pit-results-overall.png)
4. **pit-results-model.png** - Mutation results for model classes (Product, Customer, Order)
![alt text](Screenshots/pit-results-model.png)
5. **pit-results-service.png** - Mutation results for service classes (InventoryService, PaymentService, OrderService)
![alt text](Screenshots/pit-results-service.png)

## References

- [PIT Mutation Testing](https://pitest.org/)
- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Maven Surefire Plugin](https://maven.apache.org/surefire/maven-surefire-plugin/)

