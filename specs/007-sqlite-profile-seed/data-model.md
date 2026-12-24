# Data Model: SQLite Profile

Seeded tables (matching JPA entities):
- `users` (`id`, `username`, `avatar_url`)
- `user_settings` (`user_id`, `visibility`)
- `relationships` (`id`, `follower_id`, `followee_id`, `created_at`)
- `posts` (`id`, `author_id`, `content`, `created_at`)
