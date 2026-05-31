package com.webme.websocket;

import com.webme.user.User;
import com.webme.user.UserRepository;
import java.security.Principal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.util.StringUtils;

public final class StompPrincipalHelper {
    private StompPrincipalHelper() {}

    public static Long extractUserId(Principal principal, UserRepository repo) {
        if (principal instanceof UsernamePasswordAuthenticationToken token) {
            Object p = token.getPrincipal();
            if (p instanceof User u && u.getId() != null) return u.getId();
            String name = token.getName();
            if (StringUtils.hasText(name)) {
                return repo.findByUsername(name).map(User::getId).orElse(null);
            }
        }
        return null;
    }
}
