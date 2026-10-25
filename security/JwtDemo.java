package security;

//Author @dsa.java.hub
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * JWT (HS256) auth flow.
 * A token is three Base64URL parts joined by dots: header . payload . signature.
 * The signature is HMAC-SHA256 over "header.payload" with a secret only the server knows.
 * The payload is only encoded, NOT encrypted: anyone can read it. But nobody can change it without
 * the signature breaking, so the server rejects a token whose payload was edited.
 * (Never put secrets in a JWT payload. Real tokens also need the secret kept out of the source code.)
 */
public class JwtDemo {

    static final Base64.Encoder URL_ENCODER = Base64.getUrlEncoder().withoutPadding();

    static String base64(String text) {
        return URL_ENCODER.encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    static String sign(String data, byte[] secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return URL_ENCODER.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    static boolean verify(String jwt, byte[] secret) throws Exception {
        String[] parts = jwt.split("\\.");
        return sign(parts[0] + "." + parts[1], secret).equals(parts[2]);
    }

    static String verdict(boolean valid) {
        return valid ? "valid -> 200" : "invalid -> 401";
    }

    public static void main(String[] args) throws Exception {
        byte[] secret = "server-only-secret-key-32-bytes!".getBytes(StandardCharsets.UTF_8);

        String header = base64("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
        String payload = base64("{\"sub\":\"nakul\",\"role\":\"user\",\"exp\":1761300000}");
        String signature = sign(header + "." + payload, secret);
        String jwt = header + "." + payload + "." + signature;
        System.out.println("token: " + jwt);
        System.out.println("verify original -> " + verdict(verify(jwt, secret)));

        // An attacker edits the payload to role=admin but cannot recompute the signature without the secret.
        String forgedPayload = base64("{\"sub\":\"nakul\",\"role\":\"admin\",\"exp\":1761300000}");
        String forged = header + "." + forgedPayload + "." + signature;
        String expectedSignature = sign(header + "." + forgedPayload, secret);
        System.out.println("forged payload: " + forgedPayload);
        System.out.println("verify forged -> " + verdict(verify(forged, secret))
                + " (expected sig " + expectedSignature.substring(0, 10) + "..., got " + signature.substring(0, 10) + "...)");

        System.out.println("anyone can decode payload: "
                + new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8));
    }
}
