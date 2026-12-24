# Research: Real JWT Signature Validation & Perf Bypass Profile

1. **`jjwt` 0.12.6**: `Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token)` validates HS256 signature and `exp` automatically, throwing `JwtException` on invalid/expired/unsigned tokens.
2. **Profile Split**: `@Profile("!perf")` for `SecurityConfig` (real JWT) and `@Profile("perf")` for `PerfSecurityConfig` (permissive Bearer).
