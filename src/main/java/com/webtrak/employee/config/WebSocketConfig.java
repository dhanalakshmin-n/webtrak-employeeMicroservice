package com.webtrak.employee.config;

import com.webtrak.employee.security.JwtSupport;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

/**
 * WebSocket STOMP: /ws/leave-updates, topic /topic/leave/{userId}.
 * JWT validated at handshake (query param ?token=). Employee can subscribe only to /topic/leave/{theirUserId}.
 */
@Configuration
@EnableWebSocketMessageBroker
@Order(Ordered.HIGHEST_PRECEDENCE + 99)
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtSupport jwtSupport;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws/leave-updates")
                .setHandshakeHandler(new JwtHandshakeHandler(jwtSupport))
                .setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new LeaveTopicSubscriptionInterceptor());
    }

    /**
     * Validates JWT at handshake. Token from query param ?token= or header Authorization.
     * Sets principal with name = userId (string) for subscription checks.
     */
    private static class JwtHandshakeHandler extends DefaultHandshakeHandler {
        private final JwtSupport jwtSupport;

        JwtHandshakeHandler(JwtSupport jwtSupport) {
            this.jwtSupport = jwtSupport;
        }

        @Override
        protected Principal determineUser(org.springframework.http.server.ServerHttpRequest request,
                                          WebSocketHandler webSocketHandler,
                                          Map<String, Object> attributes) {
            String token = null;
            if (request instanceof org.springframework.http.server.ServletServerHttpRequest servletRequest) {
                String auth = servletRequest.getServletRequest().getHeader("Authorization");
                if (auth != null && auth.startsWith("Bearer ")) {
                    token = auth.substring(7).trim();
                }
                if (token == null || token.isEmpty()) {
                    token = servletRequest.getServletRequest().getParameter("token");
                }
            }
            if (token == null || token.isEmpty() || !jwtSupport.validateToken(token)) {
                return null;
            }
            Long userId = jwtSupport.getUserIdFromToken(token);
            if (userId == null) return null;
            return () -> userId.toString();
        }
    }

    /**
     * Employee can subscribe ONLY to /topic/leave/{theirUserId}.
     */
    private static class LeaveTopicSubscriptionInterceptor implements ChannelInterceptor {

        @Override
        public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
            StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
            if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                String destination = accessor.getDestination();
                if (destination != null && destination.startsWith("/topic/leave/")) {
                    String pathUserId = destination.length() > 13 ? destination.substring(13).trim() : "";
                    Principal principal = accessor.getUser();
                    if (principal == null || principal.getName() == null || pathUserId.isEmpty()) {
                        return null; // reject: no principal or empty path
                    }
                    if (!principal.getName().equals(pathUserId)) {
                        return null; // cross-user subscription not allowed
                    }
                }
            }
            return message;
        }
    }
}
