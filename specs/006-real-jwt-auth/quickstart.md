# Quickstart: Real JWT Signature Validation & Perf Bypass Profile

## Default Profile (Real JWT Required)

```bash
./mvnw spring-boot:run
```

## Perf Profile (Bypass JWT for k6)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=perf
k6 run load-tests/feed-load.js
```
