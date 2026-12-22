# Research: Default & Perf Profile Permissive JWT Auth

- `@Profile({"default", "perf"})` on `SecurityConfig` activates `BearerTokenFilter` for both `default` and `perf` profiles.
- `application-perf.yaml` sets `newsfeed.edge.rate-limit-per-minute: 10000`.
