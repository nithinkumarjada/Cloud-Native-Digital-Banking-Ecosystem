package com.cloudbank.common.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

public final class JwtSupport {
    private JwtSupport() {
    }

    public static String createToken(String subject, String role, String secret, long ttlSeconds) {
        String header = base64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        long exp = Instant.now().plusSeconds(ttlSeconds).getEpochSecond();
        String payload = base64("{\"sub\":\"%s\",\"role\":\"%s\",\"exp\":%d}".formatted(subject, role, exp));
        return header + "." + payload + "." + sign(header + "." + payload, secret);
    }

    public static Optional<Map<String, String>> verify(String token, String secret) {
        String[] parts = token == null ? new String[0] : token.split("\\.");
        if (parts.length != 3 || !constantTimeEquals(parts[2], sign(parts[0] + "." + parts[1], secret))) {
            return Optional.empty();
        }
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        String subject = extract(payload, "sub");
        String role = extract(payload, "role");
        long exp = Long.parseLong(extract(payload, "exp"));
        if (Instant.now().getEpochSecond() > exp) {
            return Optional.empty();
        }
        return Optional.of(Map.of("sub", subject, "role", role));
    }

    private static String extract(String json, String key) {
        String marker = "\"" + key + "\":";
        int start = json.indexOf(marker) + marker.length();
        if (json.charAt(start) == '"') {
            int valueStart = start + 1;
            return json.substring(valueStart, json.indexOf('"', valueStart));
        }
        int end = json.indexOf(',', start);
        return json.substring(start, end == -1 ? json.indexOf('}', start) : end);
    }

    private static String base64(String value) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String sign(String value, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to sign JWT", ex);
        }
    }

    private static boolean constantTimeEquals(String left, String right) {
        return java.security.MessageDigest.isEqual(
                left.getBytes(StandardCharsets.UTF_8),
                right.getBytes(StandardCharsets.UTF_8)
        );
    }
}
