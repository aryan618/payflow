# 💳 PayFlow — Payment Handling System

A mock payment handling system built with **Java 21 + Spring Boot 3.3 + MySQL**, featuring a premium admin dashboard.

> ⚠️ This is a **learning project** with simulated payments. No real money is involved.

![Dashboard](https://img.shields.io/badge/Dashboard-Dark_Theme-6366f1?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-green?style=for-the-badge&logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql)

## ✨ Features

| Feature | Description |
|---------|-------------|
| 💳 **Payment Checkout** | Create payments with multiple methods (Card, UPI, Net Banking, Wallet) |
| ⏳ **Async Processing** | Mock processor with configurable success rate & processing delay |
| 📊 **Status Tracking** | Full lifecycle: PENDING → PROCESSING → COMPLETED/FAILED |
| 💰 **Refunds** | Full & partial refunds with customer balance restoration |
| 📜 **Transaction History** | CHARGE and REFUND transaction records |
| 👥 **Customer Management** | Full CRUD with wallet balances |
| 🔔 **Webhook Events** | Events fired at every state change + retry capability |
| 🎨 **Admin Dashboard** | Premium dark UI with charts, tables, modals, and real-time updates |

## 🏗️ Architecture

```
Browser (Dashboard) → REST Controllers → Services → JPA Repositories → MySQL
                                            ↓
                                    Mock Payment Processor (Async)
                                            ↓
                                    Webhook Event Service
```

## 🚀 Getting Started

### Prerequisites
- **Java 21** or later
- **Maven 3.9+**
- **MySQL 8.0+**

### Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/aryan618/payflow.git
   cd payflow
   ```

2. **Create MySQL database**
   ```sql
   CREATE DATABASE payment_system;
   ```

3. **Configure database credentials**
   
   Edit `src/main/resources/application.properties`:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=YOUR_PASSWORD
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Open the dashboard**
   
   Navigate to [http://localhost:8080](http://localhost:8080)

## 📡 API Endpoints

### Customers
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/customers` | Create customer |
| `GET` | `/api/customers` | List all customers |
| `GET` | `/api/customers/{id}` | Get customer by ID |
| `PUT` | `/api/customers/{id}` | Update customer |
| `DELETE` | `/api/customers/{id}` | Delete customer |

### Payments
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/payments` | Create payment |
| `GET` | `/api/payments` | List payments (filter by `status`, `customerId`) |
| `GET` | `/api/payments/{paymentId}` | Get payment details |
| `POST` | `/api/payments/{paymentId}/process` | Trigger async processing |
| `POST` | `/api/payments/{paymentId}/refund` | Initiate refund |

### Transactions
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/transactions` | List all transactions |
| `GET` | `/api/transactions/{transactionId}` | Get transaction details |

### Webhooks
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/webhooks` | List webhook events |
| `POST` | `/api/webhooks/{eventId}/retry` | Retry failed webhook |

### Admin
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/admin/stats` | Dashboard statistics |
| `GET` | `/api/admin/recent-payments` | Recent payments |

## 🧪 Mock Payment Processor

The mock processor simulates real payment gateway behavior:

- **Processing delay**: 1-3 seconds (configurable)
- **Success rate**: 80% (configurable)
- **Failure reasons**: Randomly selected from pool (insufficient funds, card declined, etc.)
- **Webhook events**: Fired at every state transition

Configure in `application.properties`:
```properties
payment.mock.success-rate=80
payment.mock.min-delay-ms=1000
payment.mock.max-delay-ms=3000
```

## 🛠️ Tech Stack

- **Backend**: Java 21, Spring Boot 3.3, Spring Data JPA, Hibernate
- **Database**: MySQL 8.0
- **Frontend**: HTML5, CSS3, JavaScript (Vanilla), Chart.js
- **Build**: Maven

## 📂 Project Structure

```
src/main/java/com/payment/system/
├── config/          # CORS, async configuration
├── controller/      # REST API endpoints
├── dto/             # Request/Response DTOs
├── exception/       # Global error handling
├── model/           # JPA entities & enums
├── repository/      # Spring Data JPA repositories
└── service/         # Business logic & mock processor

src/main/resources/
├── static/          # Admin dashboard (HTML/CSS/JS)
├── application.properties
└── data.sql         # Seed data
```

## 📝 License

This project is for learning purposes.
