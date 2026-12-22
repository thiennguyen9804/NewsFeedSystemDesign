# Quickstart: Testing Suite

## Run Unit & Cucumber BDD Tests

```bash
./mvnw test
```

## Run k6 Load Test

1. Start the app: `./mvnw spring-boot:run`
2. Run k6:
   ```bash
   k6 run load-tests/feed-load.js
   ```
