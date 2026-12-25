# Quickstart: Cache-Backed Feed Timeline

## Prerequisites

- JDK 25
- Repository dependencies available through Maven

## Focused validation

```bash
./mvnw test -Dtest=FeedWriteServiceTest,FeedQueryServiceTest
```

Expected result: both test classes pass. Tests verify cache-backed append, max-size trimming, bounded cursor reads, cache-miss behavior, and no timeline database fallback.

## Full validation

```bash
./mvnw test
```

Expected result: all unit and root-located Cucumber tests pass; existing feed API and non-timeline behavior remain unchanged.
