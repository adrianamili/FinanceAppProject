
package financeapp.security;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthService {

    private static ConcurrentHashMap<String, String> activeTokens = new ConcurrentHashMap<>();

    public static String login(String username, String password) {
        if ("admin".equals(username) && "1234".equals(password))
        {
            String token = UUID.randomUUID().toString();
            activeTokens.put(token, username);
            return token;

        }
        return null;
    }

    public static boolean validateToken(String token) {
        return activeTokens.containsKey(token);
    }
}
