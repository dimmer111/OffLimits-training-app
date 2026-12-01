package hu.offlimits.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import hu.offlimits.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Egyszerű HMAC-SHA256 aláírású token (JWT-szerű): base64url(payload).base64url(aláírás) */
@Component
public class TokenService {
    public record Claims(Role role, long id) {}

    private final byte[] key;
    private final long ttlSeconds;
    private final ObjectMapper om = new ObjectMapper();

    public TokenService(@Value("${app.jwt-secret}") String secret,
                        @Value("${app.token-days:7}") long days) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("app.jwt-secret must be at least 32 characters");
        }
        this.key = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlSeconds = days * 86400;
    }

    public String create(Role role, long id) {
        try {
            Map<String, Object> p = new LinkedHashMap<>();
            p.put("k", role == Role.ADMIN ? "a" : "u");
            p.put("id", id);
            p.put("exp", Instant.now().getEpochSecond() + ttlSeconds);
            String body = b64(om.writeValueAsBytes(p));
            return body + "." + b64(sign(body));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** @return null, ha a token érvénytelen vagy lejárt */
    public Claims parse(String token) {
        try {
            if (token == null) return null;
            int dot = token.indexOf('.');
            if (dot < 1) return null;
            String body = token.substring(0, dot);
            byte[] sig = Base64.getUrlDecoder().decode(token.substring(dot + 1));
            if (!MessageDigest.isEqual(sig, sign(body))) return null;
            Map<?, ?> p = om.readValue(Base64.getUrlDecoder().decode(body), Map.class);
            long exp = ((Number) p.get("exp")).longValue();
            if (exp < Instant.now().getEpochSecond()) return null;
            return new Claims("a".equals(p.get("k")) ? Role.ADMIN : Role.USER, ((Number) p.get("id")).longValue());
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] sign(String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
    }

    private static String b64(byte[] b) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
