// U2410015 - Abdusamatov Muslim
package server_client;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class SessionStore {
    private static final Duration LIFETIME = Duration.ofHours(8);
    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();

    private SessionStore() {}

    static String create(String username, String role) {
        Instant now = Instant.now();
        SESSIONS.entrySet().removeIf(entry -> !entry.getValue().expiresAt().isAfter(now));
        String token = UUID.randomUUID().toString();
        SESSIONS.put(token, new Session(username, role, now.plus(LIFETIME)));
        return token;
    }

    static Session find(String token) {
        Session session = SESSIONS.get(token);
        if (session != null && !session.expiresAt().isAfter(Instant.now())) {
            SESSIONS.remove(token, session);
            return null;
        }
        return session;
    }

    static boolean remove(String token) {
        return SESSIONS.remove(token) != null;
    }

    record Session(String username, String role, Instant expiresAt) {}
}
