## Smart Locker Reservation System (Spring Boot)

### Requirements
- Java 17+
- MySQL 8+

### Configure database
Edit `src/main/resources/application.yml`:
- `spring.datasource.username`
- `spring.datasource.password`

Database name: `smart_locker` (auto-created if missing).

### Run
From the project root:

```bash
.\mvnw.cmd spring-boot:run
```

### Auth
- `POST /auth/login` returns an `otpCode` in the response (**dev-mode**).
- `POST /auth/verify-otp` returns a `token`.
- Use header `X-Auth-Token: <token>` for protected APIs (reserve/unlock/admin).

### API quick examples

Login:

```bash
curl -X POST http://localhost:8080/auth/login -H "Content-Type: application/json" -d "{\"phone\":\"+15550000002\"}"
```

Verify OTP:

```bash
curl -X POST http://localhost:8080/auth/verify-otp -H "Content-Type: application/json" -d "{\"phone\":\"+15550000002\",\"otp\":\"123456\"}"
```

Reserve (replace token):

```bash
curl -X POST http://localhost:8080/reserve ^
  -H "Content-Type: application/json" ^
  -H "X-Auth-Token: <token>" ^
  -d "{\"terminalId\":1,\"size\":\"SMALL\",\"reservationStart\":\"2026-03-13T12:00:00\",\"reservationEnd\":\"2026-03-13T14:00:00\"}"
```

Unlock via QR:

```bash
curl -X POST http://localhost:8080/unlock/qr -H "Content-Type: application/json" -H "X-Auth-Token: <token>" -d "{\"qrCodeData\":\"QR-...\"}"
```

