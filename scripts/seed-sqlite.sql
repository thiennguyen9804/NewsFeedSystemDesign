INSERT OR IGNORE INTO users (id, username, avatar_url) VALUES
  ('user-1', 'alice', 'https://cdn.example.com/avatars/alice.png'),
  ('user-2', 'bob', 'https://cdn.example.com/avatars/bob.png'),
  ('celeb-1', 'celebrity', 'https://cdn.example.com/avatars/celeb.png');

INSERT OR IGNORE INTO user_settings (user_id, visibility) VALUES
  ('user-1', 'public'),
  ('user-2', 'public'),
  ('celeb-1', 'public');

INSERT OR IGNORE INTO relationships (id, follower_id, followee_id, created_at) VALUES
  ('rel-1', 'user-1', 'user-2', '2026-12-24T00:00:00Z'),
  ('rel-2', 'user-1', 'celeb-1', '2026-12-24T00:00:00Z');

INSERT OR IGNORE INTO posts (id, author_id, content, created_at) VALUES
  ('post-seed-1', 'user-2', 'Hello from Bob (SQLite seed)', '2026-12-24T01:00:00Z'),
  ('post-seed-2', 'celeb-1', 'Hello from Celebrity (SQLite seed)', '2026-12-24T02:00:00Z');
