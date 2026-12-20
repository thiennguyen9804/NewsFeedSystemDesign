# Research: NewsFeed OpenAPI Entities

## Decisions

1. **OpenAPI Version: 3.0.3**
   - Rationale: Widest tooling, validator, and codegen compatibility; supports `nullable: true` for `next_cursor` and `avatar_url`.
   - Alternative considered: OpenAPI 3.1.0 (rejected per user clarification).

2. **Single Contract File: `contracts/openapi.yaml`**
   - Rationale: Keeps all HTTP edge paths, security schemes, and bounded-context/event schemas self-contained in one discoverable artifact.
   - Alternative considered: Split per-module schema files (rejected per user clarification).

3. **ID-Only Cross-Module References**
   - Rationale: Enforces Constitution Principle I & `docs/ARCHITECTURE.md` rules (`author_id`, `post_id`, `owner_id`, `recipient_id` as `type: string`).
   - Note: `HydratedFeedItem` is a read-model projection assembled by the Feed module at read time, so it embeds `AuthorSummary` (`id`, `username`, `avatar_url`) as a DTO, not a foreign ORM entity.
