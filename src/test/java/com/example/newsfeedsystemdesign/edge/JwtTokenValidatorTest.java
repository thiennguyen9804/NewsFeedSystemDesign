package com.example.newsfeedsystemdesign.edge;

import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenValidatorTest {

    private static final String SECRET = "test-secret-key-with-at-least-32-bytes!!";
    private JwtTokenValidator validator;
    private SecretKey key;

    @BeforeEach
    void setUp() {
        NewsFeedProperties props = new NewsFeedProperties();
        props.getSecurity().setJwtSecret(SECRET);
        validator = new JwtTokenValidator(props);
        key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void validJwt_returnsSubject() {
        String token = Jwts.builder()
                .subject("user-123")
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .signWith(key)
                .compact();

        assertThat(validator.validateAndExtractSubject(token)).contains("user-123");
    }

    @Test
    void expiredOrTamperedOrUnsignedToken_returnsEmpty() {
        String expired = Jwts.builder()
                .subject("user-123")
                .expiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(key)
                .compact();

        assertThat(validator.validateAndExtractSubject(expired)).isEmpty();
        assertThat(validator.validateAndExtractSubject("not-a-jwt")).isEmpty();
        assertThat(validator.validateAndExtractSubject("eyJhbGciOiJub25lIn0.eyJzdWIiOiJ1MSJ9.")).isEmpty();
    }
}
