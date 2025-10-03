#For DB connection
Just connect your postgresql database using application.properties file by entering the database url and owner name and password, it will create schema accordingly. 
 
 
 # 🏦 MiniBank - Banking Application Backend

A comprehensive Spring Boot banking application that provides essential banking operations including customer management, account creation, and transaction processing with complete test coverage.

## 🚀 Features

### 🔐 Core Banking Operations
- **Customer Management**: Create, update, view, and manage customer profiles
- **Account Management**: Support for multiple account types (Savings & Current)
- **Transaction Processing**: Deposit, withdrawal, and transfer operations
- **Transaction History**: Complete audit trail with reference numbers
- **Balance Management**: Real-time balance updates with validation

### 🏗️ Technical Features
- **RESTful API Design**: Industry-standard REST endpoints
- **Swagger Documentation**: Interactive API documentation
- **Exception Handling**: Global exception handling with proper HTTP status codes
- **Input Validation**: Comprehensive data validation using Bean Validation
- **Database Integration**: PostgreSQL with JPA/Hibernate
- **Comprehensive Testing**: 104+ unit tests with 85%+ coverage

## 📋 API Capabilities

### 👤 Customer Management APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/customers` | Create a new customer |
| `GET` | `/api/customers` | Get all customers |
| `GET` | `/api/customers/{id}` | Get customer by ID |
| `PUT` | `/api/customers/{id}` | Update customer details |
| `DELETE` | `/api/customers/{id}` | Delete customer |
| `GET` | `/api/customers/email/{email}` | Get customer by email |

**Customer Features:**
- ✅ Unique email and phone number validation
- ✅ Complete profile management
- ✅ Multiple accounts per customer support
- ✅ Audit trails with creation/update timestamps

### 🏧 Account Management APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/accounts` | Create new account (Savings/Current) |
| `GET` | `/api/accounts` | Get all accounts |
| `GET` | `/api/accounts/{id}` | Get account by ID |
| `GET` | `/api/accounts/number/{accountNumber}` | Get account by account number |
| `GET` | `/api/accounts/customer/{customerId}` | Get all accounts for a customer |
| `GET` | `/api/accounts/customer/{customerId}/type/{type}` | Get accounts by customer and type |
| `DELETE` | `/api/accounts/{id}` | Delete account (zero balance required) |

**Account Features:**
- ✅ **Multiple Account Types**: SAVINGS and CURRENT accounts
- ✅ **Multiple Accounts**: Same customer can have multiple accounts of same/different types
- ✅ **Unique Account Numbers**: Auto-generated unique account numbers
- ✅ **Initial Deposit**: Support for initial deposit during account creation
- ✅ **Balance Tracking**: Real-time balance management

### 💰 Transaction Management APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/transactions/deposit` | Deposit money to account |
| `POST` | `/api/transactions/withdraw` | Withdraw money from account |
| `POST` | `/api/transactions/transfer` | Transfer money between accounts |
| `GET` | `/api/transactions/account/{accountId}` | Get transaction history |
| `GET` | `/api/transactions/account/{accountId}/type/{type}` | Get transactions by type |
| `GET` | `/api/transactions/account/{accountId}/date-range` | Get transactions by date range |
| `GET` | `/api/transactions/reference/{referenceNumber}` | Get transaction by reference |

**Transaction Features:**
- ✅ **Three Transaction Types**:
  - **DEPOSIT**: Add money to any account
  - **WITHDRAWAL**: Remove money with balance validation
  - **TRANSFER**: Move money between any accounts (same or different customers)
- ✅ **Balance Validation**: Prevents overdrafts and insufficient fund transactions
- ✅ **Reference Numbers**: Unique transaction references for tracking
- ✅ **Audit Trail**: Complete transaction history with timestamps
- ✅ **Cross-Account Transfers**: Transfer between any accounts in the system

## 🗄️ Database Schema

### Entities Overview
```
Customer (1) ←→ (N) Account (1) ←→ (N) Transaction
                     ↑
                     └─ (N) Transaction (as toAccount for transfers)
```

### Key Tables
- **customers**: Customer profile information
- **accounts**: Bank accounts with types and balances
- **transactions**: All financial transactions with references

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.5.6
- **Language**: Java 21
- **Database**: PostgreSQL
- **ORM**: JPA/Hibernate
- **Documentation**: Swagger/OpenAPI 3
- **Validation**: Bean Validation (JSR-303)
- **Testing**: JUnit 5, Mockito, MockMvc
- **Build Tool**: Maven

## 🚀 Getting Started

### Prerequisites
- Java 21+
- Maven 3.6+
- PostgreSQL database

### Running the Application
```bash
# Clone the repository
git clone <repository-url>

# Navigate to project directory
cd minibank

# Run the application
./mvnw spring-boot:run
```

### Access Points
- **Application**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## 🧪 Testing Strategy & Approach

Our testing approach ensures **85%+ code coverage** across all application layers with comprehensive test scenarios.

### 📊 Test Coverage Statistics
- **Total Tests**: 104+ comprehensive test cases
- **Coverage**: 85%+ across all layers
- **Test Categories**: 7 different test class types
- **Frameworks**: JUnit 5, Mockito, Spring Boot Test

### 🎯 Testing Layers

#### 1. **Controller Layer Tests** (REST API Testing)
**Files**: `*ControllerTest.java`
- **CustomerControllerTest**: 8 test methods
- **AccountControllerTest**: 10 test methods  
- **TransactionControllerTest**: 11 test methods

**What's Tested:**
- ✅ **HTTP Request/Response**: MockMvc for full request simulation
- ✅ **Status Codes**: Proper HTTP status validation (201, 200, 400, 404, etc.)
- ✅ **JSON Responses**: JsonPath validation of response structure
- ✅ **Input Validation**: Bean validation testing with invalid inputs
- ✅ **Error Scenarios**: Exception handling through controllers

```java
// Example Controller Test
@Test
void createCustomer_Success() throws Exception {
    mockMvc.perform(post("/api/customers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(customerDto)))
            .andExpect(status().isCreated())
            .andExpected(jsonPath("$.customerId").value(1L));
}
```

#### 2. **Service Layer Tests** (Business Logic Testing)
**Files**: `*ServiceTest.java`
- **CustomerServiceTest**: 12 test methods
- **AccountServiceTest**: 10 test methods
- **TransactionServiceTest**: 14 test methods

**What's Tested:**
- ✅ **Business Rules**: All banking business logic validation
- ✅ **Transaction Management**: Database transaction scenarios
- ✅ **Exception Handling**: Custom exception throwing
- ✅ **Edge Cases**: Boundary conditions and error scenarios
- ✅ **Integration Logic**: Service-to-service interactions

```java
// Example Service Test
@Test
void transfer_Success() {
    // Test transfer between accounts with balance validation
    TransactionDto result = transactionService.transfer(request);
    assertEquals(BigDecimal.valueOf(900), fromAccount.getBalance());
    assertEquals(BigDecimal.valueOf(600), toAccount.getBalance());
}
```

#### 3. **DTO Mapper Tests** (Data Transformation Testing)
**Files**: `*MapperTest.java`
- **CustomerMapperTest**: 12 test methods
- **AccountMapperTest**: 11 test methods
- **TransactionMapperTest**: 14 test methods

**What's Tested:**
- ✅ **Entity ↔ DTO Conversion**: Bidirectional mapping validation
- ✅ **Null Safety**: Null input handling
- ✅ **Relationship Mapping**: Complex object relationships
- ✅ **Edge Cases**: Empty collections, large values
- ✅ **Circular Dependencies**: Proper handling of circular references

#### 4. **Exception Handler Tests** (Error Management Testing)
**Files**: `GlobalExceptionHandlerTest.java`
- **Custom Exception Testing**: 3 test methods

**What's Tested:**
- ✅ **Custom Exceptions**: CustomerNotFoundException, AccountNotFoundException, NoBalanceException
- ✅ **HTTP Status Mapping**: Proper status codes for different exceptions
- ✅ **Error Response Structure**: Consistent error response format
- ✅ **Validation Errors**: Bean validation error handling

### 🔧 Testing Tools & Frameworks

#### **JUnit 5**
- Modern testing framework with enhanced features
- Parameterized tests and dynamic tests support
- Better assertion methods and test lifecycle management

#### **Mockito**
- Service layer mocking for isolated unit testing
- Behavior verification and stubbing
- Argument matching and capture

#### **Spring Boot Test**
- `@WebMvcTest` for controller testing
- `@MockBean` for service mocking
- Test slices for focused testing

#### **MockMvc**
- Full HTTP request/response simulation
- JSON path validation
- Content type and header testing

### 📋 Test Scenarios Covered

#### **Success Scenarios**
- ✅ All CRUD operations working correctly
- ✅ Business flows (deposit → withdraw → transfer)
- ✅ Data transformations and mappings
- ✅ Proper HTTP responses and status codes

#### **Error Scenarios**  
- ✅ Invalid input data (validation failures)
- ✅ Resource not found (404 scenarios)
- ✅ Business rule violations (insufficient balance)
- ✅ Duplicate data handling (unique constraints)

#### **Edge Cases**
- ✅ Null values and empty collections
- ✅ Boundary values (zero amounts, large numbers)
- ✅ Concurrent access scenarios
- ✅ Database constraint violations

#### **Integration Scenarios**
- ✅ Multi-service interactions
- ✅ Database transaction rollbacks
- ✅ Cross-cutting concerns (logging, validation)

### 🚀 Running Tests

```bash
# Run all tests
./mvnw test

# Run tests with coverage report
./mvnw test jacoco:report

# Run specific test class
./mvnw test -Dtest=CustomerServiceTest

# Run tests quietly (less verbose)
./mvnw test -q
```

### 📈 Test Quality Metrics

- **Fast Execution**: Tests complete in seconds
- **Reliable**: Deterministic results with proper mocking
- **Maintainable**: Clear test structure and naming
- **Comprehensive**: Covers happy paths, edge cases, and error scenarios
- **Isolated**: Each test is independent with proper setup/teardown

## 🔒 Error Handling

### Custom Exceptions
- `CustomerNotFoundException`: When customer doesn't exist
- `AccountNotFoundException`: When account doesn't exist  
- `NoBalanceException`: When insufficient funds for transaction

### Global Exception Handler
- Consistent error response format
- Proper HTTP status codes
- Validation error details
- Request/response logging

### HTTP Status Codes
- `200 OK`: Successful GET requests
- `201 Created`: Successful POST requests
- `204 No Content`: Successful DELETE requests
- `400 Bad Request`: Validation errors or business rule violations
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Unexpected server errors

## 📝 Request/Response Examples

### Create Customer
```json
POST /api/customers
{
  "firstName": "John",
  "lastName": "Doe", 
  "email": "john.doe@example.com",
  "phoneNumber": "1234567890",
  "address": "123 Main St"
}
```

### Create Account
```json
POST /api/accounts
{
  "customerId": 1,
  "accountType": "SAVINGS",
  "initialDeposit": 1000.00
}
```

### Transfer Money
```json
POST /api/transactions/transfer
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 500.00,
  "description": "Monthly transfer"
}
```

## 🏆 Key Achievements

- ✅ **Complete Banking Operations**: All essential banking features implemented
- ✅ **Industry Standards**: Following REST API and Spring Boot best practices
- ✅ **Comprehensive Testing**: 85%+ test coverage with multiple testing strategies
- ✅ **Production Ready**: Error handling, validation, and documentation
- ✅ **Scalable Architecture**: Clean separation of concerns and modular design
- ✅ **API Documentation**: Complete Swagger/OpenAPI documentation
- ✅ **Database Design**: Proper relationships and constraints

This ensures **fast feedback**, **reliable results**, and **maintainable test code** while achieving comprehensive coverage across all application layers.
