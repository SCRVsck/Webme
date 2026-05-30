package com.webme.websocket;

import com.webme.presence.PresenceService;
import com.webme.security.JwtService;
import com.webme.user.User;
import com.webme.user.UserRepository;
import java.security.Principal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class StompJwtChannelInterceptor implements ChannelInterceptor {

    private static final Logger log = LoggerFactory.getLogger(StompJwtChannelInterceptor.class);

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final PresenceService presenceService;

    public StompJwtChannelInterceptor(
            JwtService jwtService, UserRepository userRepository, PresenceService presenceService) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.presenceService = presenceService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }
        try {
            accessor.setLeaveMutable(true);
        } catch (IllegalStateException e) {
            return message;
        }

        String authHeader = resolveAuthHeader(accessor);
        if (accessor.getUser() == null
                && StringUtils.hasText(authHeader)
                && authHeader.startsWith("Bearer ")) {
            authenticate(accessor, authHeader.substring(7));
        } else if (StompCommand.CONNECT.equals(accessor.getCommand())
                && accessor.getUser() == null
                && !StringUtils.hasText(authHeader)) {
            log.warn("STOMP CONNECT missing Authorization header");
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand()) && accessor.getUser() != null) {
            if (accessor.getUser() instanceof UsernamePasswordAuthenticationToken token
                    && token.getPrincipal() instanceof User u) {
                String sid = accessor.getSessionId();
                if (StringUtils.hasText(sid)) {
                    presenceService.markOnline(u.getId(), sid);
                }
            }
        }

        if (StompCommand.SEND.equals(accessor.getCommand()) && accessor.getUser() != null) {
            String sid = accessor.getSessionId();
            if (StringUtils.hasText(sid)) {
                presenceService.refreshSession(sid);
            }
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            if (!validatePrivateTopicSubscribe(accessor)) {
                return null;
            }
        }

        return MessageBuilder.createMessage(message.getPayload(), accessor.getMessageHeaders());
    }

    private boolean validatePrivateTopicSubscribe(StompHeaderAccessor accessor) {
        String dest = accessor.getDestination();
        Long topicUserId = StompWsTopics.parseRestrictedUserSuffix(dest);
        if (topicUserId == null) {
            return true;
        }
        User me = extractUser(accessor.getUser());
        if (me == null || !me.getId().equals(topicUserId)) {
            log.warn("Rejected illegal SUBSCRIBE destination={} sessionUserId={}", dest, me != null ? me.getId() : null);
            return false;
        }
        return true;
    }

    private User extractUser(Principal principal) {
        if (principal instanceof UsernamePasswordAuthenticationToken token) {
            Object p = token.getPrincipal();
            if (p instanceof User u) {
                return u;
            }
            String name = token.getName();
            if (StringUtils.hasText(name)) {
                return userRepository.findByUsername(name).orElse(null);
            }
        }
        return null;
    }

    private void authenticate(StompHeaderAccessor accessor, String token) {
        try {
            if (jwtService.isTokenExpired(token)) {
                return;
            }
            String username = jwtService.extractSubject(token);
            User user = userRepository.findByUsername(username).orElse(null);
            if (user == null) {
                return;
            }

            UsernamePasswordAuthenticationToken principal =
                    new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
            accessor.setUser(principal);
        } catch (Exception ignored) {
            log.warn("STOMP JWT parse failed (token invalid/expired/secret mismatch)");
        }
    }

    private String resolveAuthHeader(StompHeaderAccessor accessor) {
        List<String> authHeaders = accessor.getNativeHeader("Authorization");
        if (authHeaders != null && !authHeaders.isEmpty()) {
            return authHeaders.get(0);
        }
        List<String> alt = accessor.getNativeHeader("authorization");
        if (alt != null && !alt.isEmpty()) {
            return alt.get(0);
        }
        return null;
    }
}
