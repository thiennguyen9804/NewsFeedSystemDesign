DROP TABLE IF EXISTS timeline_entries;

MERGE INTO users (id, username, avatar_url) KEY (id) VALUES
  ('11111111-1111-1111-1111-111111111111', 'alice', 'https://cdn.example.com/avatars/alice.png');
MERGE INTO users (id, username, avatar_url) KEY (id) VALUES
  ('22222222-2222-2222-2222-222222222222', 'bob', 'https://cdn.example.com/avatars/bob.png');
MERGE INTO users (id, username, avatar_url) KEY (id) VALUES
  ('33333333-3333-3333-3333-333333333333', 'celebrity', 'https://cdn.example.com/avatars/celeb.png');

MERGE INTO user_settings (user_id, visibility) KEY (user_id) VALUES
  ('11111111-1111-1111-1111-111111111111', 'public');
MERGE INTO user_settings (user_id, visibility) KEY (user_id) VALUES
  ('22222222-2222-2222-2222-222222222222', 'public');
MERGE INTO user_settings (user_id, visibility) KEY (user_id) VALUES
  ('33333333-3333-3333-3333-333333333333', 'public');

MERGE INTO relationships (id, follower_id, followee_id, created_at) KEY (id) VALUES
  ('44444444-4444-4444-4444-444444444441', '11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222', TIMESTAMP WITH TIME ZONE '2026-12-24 00:00:00+00:00');
MERGE INTO relationships (id, follower_id, followee_id, created_at) KEY (id) VALUES
  ('44444444-4444-4444-4444-444444444442', '11111111-1111-1111-1111-111111111111', '33333333-3333-3333-3333-333333333333', TIMESTAMP WITH TIME ZONE '2026-12-24 00:00:00+00:00');

MERGE INTO posts (id, author_id, content, created_at) KEY (id) VALUES
  ('55555555-5555-5555-5555-555555555551', '22222222-2222-2222-2222-222222222222', 'Hello from Bob (H2 seed)', TIMESTAMP WITH TIME ZONE '2026-12-24 01:00:00+00:00');
MERGE INTO posts (id, author_id, content, created_at) KEY (id) VALUES
  ('55555555-5555-5555-5555-555555555552', '33333333-3333-3333-3333-333333333333', 'Hello from Celebrity (H2 seed)', TIMESTAMP WITH TIME ZONE '2026-12-24 02:00:00+00:00');
