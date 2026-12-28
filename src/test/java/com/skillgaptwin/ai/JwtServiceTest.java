package com.skillgaptwin.ai;

import com.skillgaptwin.ai.entity.User;
import com.skillgaptwin.ai.enums.UserRole;
import com.skillgaptwin.ai.service.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private static final String TEST_SECRET = "dGVzdC1vbmx5LXNlY3JldC1rZXktMzItYnl0ZXMtbG9uZyE=";
    private static final String OTHER_SECRET = "YW5vdGhlci10ZXN0LW9ubHktc2VjcmV0LWtleS0zMi1ieXRlcyE=";

    @Test
    void generatesAndValidatesTokenClaims() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600000L, "skillgap-twin-ai");
        User user = new User("Student", "s@example.test", "hash", UserRole.STUDENT);
        ReflectionTestUtils.setField(user, "id", 42L);

        String token = jwtService.generateToken(user);
        Claims claims = jwtService.parseAndValidateClaims(token);

        assertNotNull(claims);
        assertEquals(42L, jwtService.extractUserId(claims));
        assertEquals(0, jwtService.extractTokenVersion(claims));
        assertEquals("STUDENT", claims.get("role"));
    }

    @Test
    void rejectsMalformedOrTamperedTokens() {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600000L, "skillgap-twin-ai");
        JwtService otherService = new JwtService(OTHER_SECRET, 3600000L, "skillgap-twin-ai");

        User user = new User("Student", "s@example.test", "hash", UserRole.STUDENT);
        ReflectionTestUtils.setField(user, "id", 1L);
        String foreignToken = otherService.generateToken(user);

        assertNull(jwtService.parseAndValidateClaims("not.a.valid.jwt"));
        assertNull(jwtService.parseAndValidateClaims(foreignToken));
    }

    @Test
    void rejectsExpiredToken() throws InterruptedException {
        JwtService jwtService = new JwtService(TEST_SECRET, 50L, "skillgap-twin-ai");
        User user = new User("Student", "s@example.test", "hash", UserRole.STUDENT);
        ReflectionTestUtils.setField(user, "id", 1L);

        String token = jwtService.generateToken(user);
        Thread.sleep(100L);

        assertNull(jwtService.parseAndValidateClaims(token));
    }

    @Test
    void failsFastWhenSecretMissingOrWeak() {
        assertThrows(IllegalStateException.class,
                () -> new JwtService("", 3600000L, "skillgap-twin-ai"));
        assertThrows(IllegalStateException.class,
                () -> new JwtService("short-secret", 3600000L, "skillgap-twin-ai"));
    }
}
