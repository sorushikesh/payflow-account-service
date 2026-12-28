# payflow-account-service

Stores accounts and their balances, and changes a balance through debit and credit.

- Port: 8082
- Database: `payflow_account`
- Collection: `accounts`

## Run

Needs JDK 21 or newer, Maven, and MongoDB on port 27017 (see `payflow-infra`).

```
mvn spring-boot:run
```

## Run the tests

```
mvn test
```

The tests use mocks, so MongoDB is not needed.

## APIs

The curl commands work in Git Bash, macOS, Linux and PowerShell 7.3 or newer. Replace `USER_ID` and `ACCOUNT_ID` with real ids.

Create an account:

```
curl -X POST http://localhost:8082/accounts -H "Content-Type: application/json" -d '{"userId":"USER_ID","balance":1000}'
```

List all accounts:

```
curl http://localhost:8082/accounts
```

Get one account (404 if not found):

```
curl http://localhost:8082/accounts/ACCOUNT_ID
```

Debit an account (404 if not found, 400 if the balance is too low):

```
curl -X POST http://localhost:8082/accounts/ACCOUNT_ID/debit -H "Content-Type: application/json" -d '{"amount":200}'
```

Credit an account (404 if not found):

```
curl -X POST http://localhost:8082/accounts/ACCOUNT_ID/credit -H "Content-Type: application/json" -d '{"amount":200}'
```
