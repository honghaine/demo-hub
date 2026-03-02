package com.example.demo.controllers;

import ch.qos.logback.core.joran.spi.HttpUtil;
import org.springframework.beans.factory.annotation.Value;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

public class HubSpotSignatureValidator {

    @Value("${hubspot.token}")
    private static String APP_SECRET;
    @Value("${hubspot.token}")
    private static String CLIENT_SECRET; // for v2/v3
    private static final long MAX_TIMESTAMP_AGE_MS = 5 * 60 * 1000; // 5 minutes
    private static final long MAX_ALLOWED_TIMESTAMP = 5 * 60 * 1000;


    public static boolean validateSignature(String signatureHeader,
                                            String timestampHeader,
                                            String requestBody) {
        if (signatureHeader == null || requestBody == null) {
            return false;
        }

        Map<String, String> sigs = parseSignatureHeader(signatureHeader);

        // Try v3 first (most secure)
        if (sigs.containsKey("v3") && timestampHeader != null) {
            if (validateV3(CLIENT_SECRET, timestampHeader, requestBody, sigs.get("v3"))) {
                return true;
            }
        }

        // Fallback to v2
        if (sigs.containsKey("v2")) {
            if (validateV2(CLIENT_SECRET, requestBody, sigs.get("v2"))) {
                return true;
            }
        }

        // Fallback to v1 (deprecated)
        if (sigs.containsKey("v1")) {
            if (validateV1(APP_SECRET, requestBody, sigs.get("v1"))) {
                return true;
            }
        }

        return false;
    }

    private static Map<String, String> parseSignatureHeader(String header) {
        Map<String, String> map = new HashMap<>();
        for (String part : header.split(",")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }


    private static boolean validateV3(String clientSecret, String timestampStr, String body, String expectedSig) {
        try {
            long timestamp = Long.parseLong(timestampStr);
            long now = System.currentTimeMillis();
            if (Math.abs(now - timestamp) > MAX_TIMESTAMP_AGE_MS) {
                return false; // replay protection
            }

            String payload = timestamp + body;
            String computed = computeHmacSha256(clientSecret, payload);
            return hmacEqual(computed, expectedSig);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static boolean validateV2(String clientSecret, String body, String expectedSig) {
        String computed = computeHmacSha256(clientSecret, body);
        return hmacEqual(computed, expectedSig);
    }

    private static boolean validateV1(String appSecret, String body, String expectedSig) {
        String computed = computeHmacSha256(appSecret, body);
        return hmacEqual(computed, expectedSig);
    }

    private static String computeHmacSha256(String key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec spec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(spec);
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }


    }

    private static boolean hmacEqual(String actual, String expected) {
        if(actual == null || expected == null || actual.length() != expected.length()) {
            return false;
        }

        int diff = 0;
        for (int i = 0; i < actual.length(); i++) {
            diff |= actual.charAt(i) ^ expected.charAt(i);
        }
        return diff == 0;


    }

    public static boolean validateV3Signature(String requestBody,
                                              String uri, long timestamp, String receivedSignature) {
        try {
            // Validate timestamp (reject if older than 5 minutes)
            long currentTime = System.currentTimeMillis();
            if (currentTime - timestamp > MAX_ALLOWED_TIMESTAMP) {
                System.out.println("Timestamp is invalid, rejecting request");
                return false;
            }

            String method = HttpUtil.RequestMethod.POST.toString();

            // Create concatenated string: method + uri + body + timestamp
            String rawString = method + uri + requestBody + timestamp;

            // Create HMAC SHA-256 hash
            Mac hmacSha256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(CLIENT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            hmacSha256.init(secretKey);

            byte[] hash = hmacSha256.doFinal(rawString.getBytes(StandardCharsets.UTF_8));

            // Base64 encode the result
            String expectedSignature = Base64.getEncoder().encodeToString(hash);

            // Compare signatures using constant-time comparison
            return MessageDigest.isEqual(expectedSignature.getBytes(), receivedSignature.getBytes());

        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Error creating HMAC SHA-256 hash", e);
        }

    }

}
