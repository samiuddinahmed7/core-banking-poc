# Test Cases

All test cases assume the three services are running per `docs/SETUP.md`. Replace `BASE1` with `http://localhost:8081` and use the seeded demo data.

| # | Case                                  | Request                                                                                          | Expected status | Expected message               |
|---|---------------------------------------|--------------------------------------------------------------------------------------------------|-----------------|--------------------------------|
| 1 | Successful top up                     | `POST /api/transactions` with alice card 4111... pin 1234 amount 50 type topup                   | 200 SUCCESS     | Top-up successful              |
| 2 | Successful withdrawal                 | Same card, amount 25, type withdraw                                                              | 200 SUCCESS     | Withdrawal successful          |
| 3 | Insufficient balance                  | Bob card 4222... pin 5678 amount 999999 type withdraw                                            | 402 DECLINED    | Insufficient balance           |
| 4 | Invalid PIN                           | Alice card 4111... pin 0000                                                                      | 402 DECLINED    | Invalid PIN                    |
| 5 | Invalid card                          | Card 4000000000000000 (not in DB) pin 1234                                                       | 402 DECLINED    | Invalid card                   |
| 6 | Unsupported card range                | Card 5555444433332222 pin 9999                                                                   | 402 DECLINED    | Card range not supported       |
| 7 | Missing required field (amount)       | Body missing `amount`                                                                            | 400             | Validation failed              |
| 8 | Non positive amount                   | `amount: -10`                                                                                    | 400             | amount must be > 0             |
| 9 | Bad type                              | `type: "transfer"`                                                                               | 400             | type must be 'withdraw' or 'topup' |
| 10 | Super Admin sees all transactions    | Login as admin, GET /api/admin/transactions                                                      | 200 OK          | Array including all the above  |
| 11 | Customer sees only own transactions  | Login as alice, GET /api/customer/transactions                                                   | 200 OK          | Only alice's card transactions |
| 12 | Customer balance reflects activity   | Alice top up 50 then withdraw 25, GET /api/customer/cards                                        | 200 OK          | Balance = 1500 + 50 - 25 = 1525|

## Reproduction script

```bash
BASE1=http://localhost:8081
BASE2=http://localhost:8082

# 1, 2
curl -s -X POST $BASE1/api/transactions -H "Content-Type: application/json" \
  -d '{"cardNumber":"4111111111111111","pin":"1234","amount":50,"type":"topup"}'
curl -s -X POST $BASE1/api/transactions -H "Content-Type: application/json" \
  -d '{"cardNumber":"4111111111111111","pin":"1234","amount":25,"type":"withdraw"}'

# 3
curl -s -X POST $BASE1/api/transactions -H "Content-Type: application/json" \
  -d '{"cardNumber":"4222222222222222","pin":"5678","amount":999999,"type":"withdraw"}'

# 4
curl -s -X POST $BASE1/api/transactions -H "Content-Type: application/json" \
  -d '{"cardNumber":"4111111111111111","pin":"0000","amount":1,"type":"topup"}'

# 5
curl -s -X POST $BASE1/api/transactions -H "Content-Type: application/json" \
  -d '{"cardNumber":"4000000000000000","pin":"1234","amount":1,"type":"topup"}'

# 6
curl -s -X POST $BASE1/api/transactions -H "Content-Type: application/json" \
  -d '{"cardNumber":"5555444433332222","pin":"9999","amount":1,"type":"topup"}'

# 10
TOKEN=$(curl -s -X POST $BASE2/api/auth/login -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | python3 -c "import sys,json;print(json.load(sys.stdin)['token'])")
curl -s $BASE2/api/admin/transactions -H "Authorization: Bearer $TOKEN"
```

## UI walkthrough

1. Open http://localhost:3000.
2. Sign in as `admin` / `admin123`. The Super Admin dashboard lists all transactions across all customers, with success and decline counts.
3. Logout, sign in as `alice` / `alice123`. The Customer dashboard shows alice's cards (with balance), a new transaction form (top up or withdraw), and her own transaction history.
4. Submit a top up using card `4111111111111111` PIN `1234`. Balance updates immediately.
5. Try card `5555444433332222`. The transaction is declined by System 1 with reason `Card range not supported`.
