package com.gorent.gorent.services;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.gorent.gorent.entity.Otp;

@Component 
public class OtpHasher {

    private static final String ALGORITHM = "HmacSHA256";
    private final SecretKeySpec key;
    private final SecureRandom random = new SecureRandom();

    public OtpHasher(@Value ("${app.otp.hmac-secret}") String base64Secret) {
        byte[] bytes = Base64.getDecoder().decode(base64Secret);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.otp.hmac-secret must be at least 32 bytes");
        }
        this.key = new SecretKeySpec(bytes, ALGORITHM);
    }

    public String generateCode() {
        return String.format("%06d", random.nextInt(1_000_000));
    }

    /** Binds the code to its purpose and subject, so a code can't be replayed elsewhere. */
    public String hash(String subjectKey, Otp.Purpose purpose, String code) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);   // Mac is not thread-safe, so one per call
            mac.init(key);
            mac.update(purpose.name().getBytes(StandardCharsets.UTF_8));
            mac.update((byte) 0);                   // separator avoids ambiguous concatenation
            mac.update(subjectKey.getBytes(StandardCharsets.UTF_8));
            mac.update((byte) 0);
            mac.update(code.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(mac.doFinal());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public boolean matches(String subjectKey, Otp.Purpose purpose, String code, String storedHash) {
        byte[] expected = hash(subjectKey, purpose, code).getBytes(StandardCharsets.UTF_8);
        byte[] actual = storedHash.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);   // constant-time compare
    }
}