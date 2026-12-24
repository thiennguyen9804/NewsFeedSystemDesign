# Data Model: Real JWT Signature Validation & Perf Bypass Profile

Configuration property added to `NewsFeedProperties.Security`:
- `newsfeed.security.jwt-secret` (HS256 secret, >= 32 bytes; configurable via `application.yaml` / env var `NEWSFEED_SECURITY_JWT_SECRET`).
