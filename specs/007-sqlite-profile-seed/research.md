# Research: SQLite Profile

- Maven `<profiles>` with `<id>sqlite</id>` dynamically adds `sqlite-jdbc` and `hibernate-community-dialects` when `-Psqlite` is passed.
- Hibernate 6+/7+ uses `org.hibernate.community.dialect.SQLiteDialect` from `hibernate-community-dialects`.
