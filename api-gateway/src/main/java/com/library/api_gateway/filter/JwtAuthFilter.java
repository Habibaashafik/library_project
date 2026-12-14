package com.library.api_gateway.filter; // change to match your gateway's base package
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * The single place where identity is decided:
 *  1. blocks internal endpoints and the copy-state endpoints that only Loan Service may call;
 *  2. removes any X-User-Id / X-User-Role sent by the client (they could be forged);
 *  3. verifies the JWT (HS256, same secret as Member Service) and checks it has not expired;
 *  4. sets X-User-Id (= sub) and X-User-Role (= first value of the "roles" claim) for Book and Loan.
 * The Authorization header is forwarded unchanged because Fines Service validates the JWT itself.
 */
@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

    private static final Set<String> PUBLIC_PATHS = Set.of("/api/auth/login", "/api/auth/register");
    private static final Set<String> ROLES = Set.of("MEMBER", "LIBRARIAN", "ADMIN");
    /** Only Loan Service may change a copy's status; members and librarians must go through loans. */
    private static final Pattern COPY_STATE = Pattern.compile("^/api/books/copies/[^/]+/(borrow|return)$");

    private final byte[] secret;

    public JwtAuthFilter(@Value("${security.jwt.secret}") String base64Secret) {
        this.secret = Base64.getDecoder().decode(base64Secret);
        if (secret.length < 32) {
            throw new IllegalArgumentException("JWT_SECRET must decode to at least 32 bytes");
        }
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (path.startsWith("/internal") || COPY_STATE.matcher(path).matches()) {
            return error(exchange, HttpStatus.FORBIDDEN, "This endpoint is not available through the gateway");
        }

        ServerHttpRequest.Builder builder = request.mutate().headers(h -> {
            h.remove("X-User-Id");
            h.remove("X-User-Role");
            h.remove("X-Internal-Service-Key");
        });

        if (PUBLIC_PATHS.contains(path)) {
            return chain.filter(exchange.mutate().request(builder.build()).build());
        }

        String auth = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            return error(exchange, HttpStatus.UNAUTHORIZED, "Missing bearer token");
        }

        try {
            SignedJWT jwt = SignedJWT.parse(auth.substring(7).trim());
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(secret))) {
                return error(exchange, HttpStatus.UNAUTHORIZED, "Invalid token");
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Date exp = claims.getExpirationTime();
            if (exp == null || exp.before(new Date())) {
                return error(exchange, HttpStatus.UNAUTHORIZED, "Token expired or has no expiry");
            }
            String userId = claims.getSubject();
            List<String> roles = claims.getStringListClaim("roles");
            String role = (roles == null || roles.isEmpty()) ? null : roles.get(0).toUpperCase();
            if (userId == null || role == null || !ROLES.contains(role)) {
                return error(exchange, HttpStatus.UNAUTHORIZED, "Token has no valid subject or role");
            }
            builder.headers(h -> {
                h.set("X-User-Id", userId);
                h.set("X-User-Role", role);
            });
            return chain.filter(exchange.mutate().request(builder.build()).build());
        } catch (Exception e) {
            return error(exchange, HttpStatus.UNAUTHORIZED, "Invalid token");
        }
    }

    /** Same error shape as the services: {timestamp, status, message, errors, path}. */
    private Mono<Void> error(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String path = exchange.getRequest().getURI().getPath().replace("\\", "").replace("\"", "");
        String body = "{\"timestamp\":\"" + Instant.now() + "\",\"status\":" + status.value()
                + ",\"message\":\"" + message + "\",\"errors\":{},\"path\":\"" + path + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }
}
