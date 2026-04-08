# E-Wallet Payment System — HCL Tech Hackathon

Industry-standard Digital Wallet Payment System built with **Spring Boot 3.2**,
fully aligned with the HCL Tech Hackathon specification (31-Jan-26).

---

## Tech Stack

| Layer       | Technology                            |
|-------------|---------------------------------------|
| Framework   | Spring Boot 3.2.5                     |
| Language    | Java 21                               |
| ORM         | Spring Data JPA / Hibernate           |
| Database    | H2 in-memory (dev) / MySQL (prod)     |
| Validation  | Jakarta Bean Validation (`@Valid`)    |
| API Docs    | SpringDoc OpenAPI 3 (Swagger UI)      |
| Build       | Maven                                 |
| Utilities   | Lombok, SLF4J                         |

---

## HCL Spec Compliance Checklist

| HCL Requirement                                                         | Implemented |
|-------------------------------------------------------------------------|-------------|
| Wallet shows customer details, account details, wallet balance          | ✅ `GET /api/v1/wallets/{id}` |
| Initiation phase: capture product details, product cost, currency       | ✅ `PaymentRequest` DTO |
| Validate if wallet balance is sufficient                                | ✅ `InsufficientBalanceException` |
| Check if it is valid currency to trade                                  | ✅ `CurrencyValidator` |
| Invoke Payment Service if validations pass                              | ✅ `PaymentServiceImpl` |
| Deduct amount from wallet, credit merchant, update ledger               | ✅ Double-entry (`TransactionLedger`) |
| Wallet fee collected after successful payment                           | ✅ `WalletFee` entity + `WalletFeeConfig` (2%) |
| Merchant credited with net amount (after deducting fee)                 | ✅ `netAmount = amount - walletFee` |
| Notification sent to merchant on successful payment                     | ✅ `NotificationService` |
| Customer notified of payment status                                     | ✅ `notifyCustomer()` |
| Audit information captured throughout the transaction                   | ✅ `AuditLog` entity + `AuditService` |
| Transaction management — failure must be compensated                    | ✅ `@Transactional` + `REQUIRES_NEW` audit |
| Open API / Swagger standards                                            | ✅ Swagger UI at `/swagger-ui.html` |
| Clean code, readability, maintainability                                | ✅ DTO layers, interfaces, Lombok |

---

## Project Structure

```
src/main/java/com/ewallet/payment/
├── audit/
│   └── AuditService.java              ← Writes audit entries at every stage
├── config/
│   ├── CurrencyValidator.java         ← Validates supported + matching currency
│   ├── SwaggerConfig.java             ← OpenAPI metadata
│   └── WalletFeeConfig.java           ← Reads ewallet.fee.percentage from properties
├── controller/
│   ├── CustomerController.java
│   ├── MerchantController.java
│   ├── PaymentController.java
│   └── WalletController.java
├── dto/
│   ├── request/                       ← Inbound DTOs with @Valid annotations
│   │   ├── CustomerCreateRequest.java
│   │   ├── MerchantCreateRequest.java
│   │   ├── PaymentRequest.java        ← productName, productCost, currency
│   │   ├── TopUpRequest.java
│   │   └── WalletCreateRequest.java
│   └── response/
│       ├── ApiResponse.java           ← Standard JSON envelope { success, message, data }
│       ├── CustomerResponse.java
│       ├── MerchantResponse.java
│       ├── TransactionResponse.java   ← amount, walletFee, netAmount breakdown
│       └── WalletResponse.java
├── entity/
│   ├── AuditLog.java                  ← Audit trail at every payment step
│   ├── Customer.java
│   ├── Merchant.java
│   ├── Transaction.java               ← Includes product details + fee fields
│   ├── TransactionLedger.java         ← Double-entry: DEBIT + CREDIT + FEE
│   ├── TransactionStatus.java         ← PENDING / SUCCESS / FAILED
│   ├── Wallet.java                    ← BigDecimal balance
│   └── WalletFee.java                 ← Fee record per transaction
├── exception/
│   ├── GlobalExceptionHandler.java    ← @RestControllerAdvice
│   ├── InsufficientBalanceException.java
│   ├── InvalidCurrencyException.java  ← Currency validation failure
│   └── ResourceNotFoundException.java
├── notification/
│   ├── NotificationService.java       ← Interface (swap to email/SMS/webhook)
│   └── NotificationServiceImpl.java   ← Log-based simulation for hackathon
├── repository/                        ← JpaRepository interfaces
├── service/                           ← Service interfaces (contracts)
└── service/impl/                      ← Service implementations
```

---

## Payment Flow (HCL Business Workflow)

```
POST /api/v1/payments
        │
        ▼
① INITIATION
  • Load wallet → show customer + balance
  • Load merchant
  • Validate currency is supported (CurrencyValidator)
  • Validate wallet currency matches payment currency
  • Check wallet balance ≥ product cost
  • Audit: PAYMENT_INITIATED, ENTITIES_LOADED, CURRENCY_VALIDATED, BALANCE_CHECK_PASSED
        │
        ▼
② PAYMENT PROCESSING
  • Deduct amount from wallet
  • Create Transaction (status = PENDING)
  • Audit: AMOUNT_DEDUCTED
        │
        ▼
③ FEE COLLECTION  (ewallet.fee.percentage = 2.00%)
  • fee     = amount × 2%
  • net     = amount − fee
  • Save WalletFee record
  • Update Transaction (walletFee, netAmount)
  • Audit: FEE_COLLECTED
        │
        ▼
④ LEDGER UPDATE (Double-entry bookkeeping)
  • WALLET_DEBIT  entry  → full amount leaves wallet
  • MERCHANT_CREDIT entry → net amount to merchant
  • WALLET_FEE entry     → fee record
  • Audit: LEDGER_UPDATED
        │
        ▼
⑤ MARK SUCCESS
  • Transaction status = SUCCESS
  • Audit: PAYMENT_COMPLETED
        │
        ▼
⑥ NOTIFICATIONS
  • notifyMerchant() — product, amount, net credited
  • notifyCustomer() — payment confirmed
  • Notification failure does NOT fail the payment
  • Audit: MERCHANT_NOTIFIED, CUSTOMER_NOTIFIED
```

On **any failure** at stages ①–④:
- `@Transactional` rolls back ALL DB changes atomically
- `AuditService` uses `Propagation.REQUIRES_NEW` → audit entries survive the rollback
- `GlobalExceptionHandler` returns a clean error JSON to the client

---

## Running the App

```bash
# Runs immediately — no MySQL setup needed (H2 in-memory)
./mvnw spring-boot:run
```

App starts on `http://localhost:8080`

### Switch to MySQL
Uncomment the MySQL block in `src/main/resources/application.properties`, set your credentials, comment out H2 block.

---

## API Documentation (Swagger)

**http://localhost:8080/swagger-ui.html**

H2 Console (view DB tables in browser): **http://localhost:8080/h2-console**
- JDBC URL: `jdbc:h2:mem:ewallet_db`
- Username: `sa` / Password: *(empty)*

---

## API Quick-Start Flow

```
1. POST /api/v1/customers           → Register customer
2. POST /api/v1/merchants           → Register merchant
3. POST /api/v1/wallets             → Create wallet (customerId + INR + balance)
4. PATCH /api/v1/wallets/{id}/top-up → Add funds
5. GET  /api/v1/wallets/{id}/balance → Check balance
6. POST /api/v1/payments            → Make payment (productName, productCost, currency)
7. GET  /api/v1/payments/wallet/{id} → View transaction history
```

---

## Sample Payment Request

```json
POST /api/v1/payments
{
  "walletId": 1,
  "merchantId": 1,
  "productName": "iPhone 15",
  "productCost": 80000.00,
  "currency": "INR"
}
```

### Sample Payment Response

```json
{
  "success": true,
  "message": "Payment processed successfully",
  "data": {
    "transactionId": 1,
    "walletId": 1,
    "merchantId": 1,
    "merchantName": "Amazon India",
    "productName": "iPhone 15",
    "productCost": 80000.00,
    "amount": 80000.00,
    "walletFee": 1600.00,
    "netAmount": 78400.00,
    "currency": "INR",
    "status": "SUCCESS",
    "createdAt": "2026-01-31T10:30:00"
  },
  "timestamp": "2026-01-31T10:30:00"
}
```

---

## Supported Currencies

`INR` `USD` `EUR` `GBP` `AED` `SGD` `JPY` `AUD` `CAD`

Configured in `CurrencyValidator.java` — extend the set to add more.

---

## Wallet Fee Configuration

Set in `application.properties` — no code change needed:
```properties
ewallet.fee.percentage=2.00   # 2% platform fee
```

---

## Running Tests

```bash
./mvnw test
```

6 unit tests covering: success path, insufficient balance, currency mismatch,
unsupported currency, entity not found, and notification failure resilience.
