package cn.agentScopeai.types.common;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class JwtUtils {

    private final Algorithm algorithm;
    private final long expireSeconds;
    private final ConcurrentHashMap<String, Long> tokenBlacklist = new ConcurrentHashMap<>();

    public JwtUtils(
            @Value("${jwt.secret:agentScope-java-secret}") String secret,
            @Value("${jwt.expire-seconds:604800}") long expireSeconds
    ) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expireSeconds = expireSeconds;
    }

    public String generateToken(String userPhone) {
        Instant now = Instant.now();
        return JWT.create()
                .withSubject(userPhone)
                .withClaim("userPhone", userPhone)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(expireSeconds)))
                .sign(algorithm);
    }

    public String getUserPhone(String token) {
        DecodedJWT decodedJWT = verify(token);
        String userPhone = decodedJWT.getClaim("userPhone").asString();
        return userPhone != null ? userPhone : decodedJWT.getSubject();
    }

    public boolean isValid(String token) {
        if (isBlacklisted(token)) {
            return false;
        }
        try {
            verify(token);
            return true;
        } catch (JWTVerificationException ex) {
            return false;
        }
    }

    public void invalidateToken(String token) {
        try {
            DecodedJWT decodedJWT = verify(token);
            Date expiresAt = decodedJWT.getExpiresAt();
            if (expiresAt != null) {
                tokenBlacklist.put(token, expiresAt.getTime());
                cleanupBlacklist();
            }
        } catch (JWTVerificationException ignored) {
            // 无效 token 无需加入黑名单
        }
    }

    private boolean isBlacklisted(String token) {
        Long expiresAt = tokenBlacklist.get(token);
        if (expiresAt == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expiresAt) {
            tokenBlacklist.remove(token);
            return false;
        }
        return true;
    }

    private void cleanupBlacklist() {
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, Long>> iterator = tokenBlacklist.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Long> entry = iterator.next();
            if (now >= entry.getValue()) {
                iterator.remove();
            }
        }
    }

    private DecodedJWT verify(String token) {
        return JWT.require(algorithm).build().verify(token);
    }
}
