# Billing System - Desktop Application

A complete Java 17 desktop billing system built with Swing UI and H2 database.

## Advance Concepts
- **Database Integration**
- **Object Oriented Programming**
- **Swing UI Integration**
- **Maven**
- **PreparedStatement**

## Features

- **Customer Management**: Add, edit, and view customers with mobile number lookup
- **Product Management**: Manage products with pricing and tax rates
- **Invoice Creation**: Create invoices with mobile number lookup flow
  - Lookup customer by mobile number
  - Create new customer if not found
  - Add multiple line items with automatic tax calculation
  - Apply invoice-level discounts
- **Payment Recording**: Record payments against invoices with automatic status updates
- **Reports**: View today's summary and customer-wise summaries

## Technology Stack

- **Java**: 17
- **UI Framework**: Swing
- **Database**: H2 (file-based, can be switched to MySQL)
- **Build Tool**: Maven
- **Persistence**: JDBC with PreparedStatement

## Project Structure

```
src/main/java/com/example/billing/
├── config/          # Database configuration and initialization
├── model/           # POJOs (Customer, Product, Invoice, etc.)
├── dao/             # DAO interfaces and JDBC implementations
├── service/         # Business logic with transactional methods
├── ui/              # Swing UI components
├── util/            # Utility classes (validation, exceptions)
└── Main.java        # Application entry point
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Building and Running

### Using Maven

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Run the application:**
   ```bash
   mvn exec:java -Dexec.mainClass="com.project.billing.Main"
   ```

   Or if you have a JAR:
   ```bash
   java -jar target/billing-system-1.0.0.jar
   ```

### Using IDE

1. Import the project as a Maven project
2. Run `com.project.billing.Main` class

## Database

The application uses H2 database by default, which creates a file-based database at `./data/billing_db.mv.db`.

### Switching to MySQL

To use MySQL instead of H2:

1. Update `DatabaseConfig.java`:
   - Set `useMySQL = true`
   - Update MySQL connection details (URL, username, password)

2. Create the MySQL database:
   ```sql
   CREATE DATABASE billing_db;
   ```

3. The schema will be created automatically on first run.

## Usage Guide

### 1. Customer Management

- **Add Customer**: Click "Add Customer" button, fill in name and mobile (required), email and address (optional)
- **Edit Customer**: Select a customer from the table and click "Edit Customer"
- **Mobile Number**: Must be unique and is used for invoice lookup

### 2. Product Management

- **Add Product**: Click "Add Product", enter name, unit price, tax rate (required)
- **Edit Product**: Select a product and click "Edit Product"
- **Deactivate**: Select a product and click "Deactivate" to mark it as inactive

### 3. Creating an Invoice

1. Click "Create Invoice" button
2. Enter customer mobile number
   - If customer exists: Customer details are shown, proceed to invoice creation
   - If customer doesn't exist: A dialog appears to create a new customer
3. In the invoice creation screen:
   - Customer information is displayed at the top
   - Select a product from dropdown
   - Enter quantity
   - Click "Add Item" to add the line item
   - Repeat for all items
   - Optionally enter invoice-level discount
   - Totals are calculated automatically
   - Click "Save Invoice" to save (transactional operation)

### 4. Recording Payments

1. Go to "Payments" tab
2. Select an invoice from the table
3. Click "Record Payment"
4. Enter payment details:
   - Payment date (defaults to today)
   - Amount (defaults to outstanding amount)
   - Payment method (CASH, CARD, UPI, BANK_TRANSFER)
   - Optional reference number
5. Click "Save"
   - Payment is recorded and invoice status is updated automatically:
     - If fully paid → Status = "PAID"
     - If partially paid → Status = "PARTIALLY_PAID"

### 5. Reports

- **Today's Summary**: Shows number of invoices, total billed, and total tax for today
- **Customer Summary**: Select a customer from dropdown to see:
  - Total billed
  - Total paid
  - Pending amount

## Architecture

### Layered Architecture

- **UI Layer**: Swing components for user interaction
- **Service Layer**: Business logic with transactional methods
- **DAO Layer**: Data access with JDBC
- **Model Layer**: POJOs representing entities

### Transactions

Critical operations use database transactions:

- **Invoice Creation**: Invoice and all line items are saved atomically
- **Payment Recording**: Payment insertion and invoice update happen in a single transaction

### Key Design Patterns

- **DAO Pattern**: Interfaces for data access, JDBC implementations
- **Service Layer**: Business logic separated from data access
- **Transaction Management**: Manual transaction handling with commit/rollback

## Notes

- The database file is created automatically on first run
- All database operations use PreparedStatement to prevent SQL injection
- Mobile number is used as the primary lookup key for customers
- Invoice numbers are auto-generated in format: INV-YYYY-NNNN
- Tax calculations are done at line item level and aggregated





