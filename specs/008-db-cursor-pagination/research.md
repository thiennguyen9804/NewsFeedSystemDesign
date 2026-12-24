# Research: Database-Level Cursor & Limit Pagination

- Spring Data JPA derived queries:
  - `findByOwnerIdOrderByCreatedAtDesc(String ownerId, Pageable pageable)`
  - `findByOwnerIdAndCreatedAtLessThanOrderByCreatedAtDesc(String ownerId, OffsetDateTime cursor, Pageable pageable)`
  - `findByAuthorIdInAndCreatedAtLessThanOrderByCreatedAtDesc(List<String> authorIds, OffsetDateTime cursor, Pageable pageable)`
- Fetching `pageSize + 1` rows avoids a separate `COUNT(*)` query.
