# API Reference

## System 1: Transaction Gateway (port 8081)

### POST /api/transactions

Public entry point. Validates inputs and routes to System 2 if the card range is supported.

Request body:
```json
{
  "cardNumber": "4111111111111111",
  "pin": "1234",
  "amount": 50.00,
  "type": "topup"
}
```

Fields:
* `cardNumber` (required): 13 to 19 digits.
* `pin` (required): 4 to 6 digits.
* `amount` (required): positive decimal.
* `type` (required): `withdraw` or `topup`.

Responses:

```jsonc
// 200 OK
{ "success": true, "status": "SUCCESS", "message": "Top-up successful",
  "referenceId": "...", "balanceAfter": 1550.00, "cardLastFour": "1111" }

// 402 Payment Required
{ "success": false, "status": "DECLINED", "message": "Invalid PIN",
  "referenceId": "...", "balanceAfter": null, "cardLastFour": null }

// 400 Bad Request (validation)
{ "error": "Validation failed", "fields": { "amount": "amount must be > 0" } }
```

Examples:

```bash
# Successful top up
curl -X POST http://localhost:8081/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"cardNumber":"4111111111111111","pin":"1234","amount":50.00,"type":"topup"}'

# Successful withdrawal
curl -X POST http://localhost:8081/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"cardNumber":"4111111111111111","pin":"1234","amount":25.00,"type":"withdraw"}'

# Unsupported card range (declined by System 1, never reaches System 2)
curl -X POST http://localhost:8081/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"cardNumber":"5555444433332222","pin":"9999","amount":10.00,"type":"topup"}'

# Invalid PIN (System 2 declines)
curl -X POST http://localhost:8081/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"cardNumber":"4111111111111111","pin":"0000","amount":10.00,"type":"topup"}'
```

## System 2: Core Banking (port 8082)

### POST /api/auth/login

```bash
curl -X POST http://localhost:8082/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"alice123"}'
```

Returns `{ token, username, role, fullName }`. Include the token as `Authorization: Bearer <token>` on subsequent requests.

### GET /api/customer/me

Returns the authenticated customer profile.

### GET /api/customer/cards

Returns the authenticated customer's cards (id, last four, balance, active flag).

### GET /api/customer/transactions

Returns the authenticated customer's transaction history.

### GET /api/admin/transactions

Returns all transactions across the system. Requires `SUPER_ADMIN` role.

### POST /api/internal/process

Internal endpoint used by System 1. Not exposed publicly in a real deployment. Validates card and PIN, applies the balance change, and writes a transaction journal entry. Same response shape as `/api/transactions`.

## Postman

A Postman collection is straightforward to create from the curl commands above. The auth flow is: POST /api/auth/login, copy `token`, set as Bearer on subsequent requests.
