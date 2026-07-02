package com.codeandcubes.core.io;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class Sha1Hash {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private Sha1Hash() {
    }

    public static String hex(String input) {
        return hex(input.getBytes(StandardCharsets.UTF_8));
    }

    public static String hex(byte[] input) {
        byte[] out = newDigest().digest(input);
        StringBuilder sb = new StringBuilder(out.length * 2);
        for (byte b : out) {
            int v = b & 0xFF;
            sb.append(HEX[v >>> 4]).append(HEX[v & 0x0F]);
        }
        return sb.toString();
    }

    private static MessageDigest newDigest() {
        try {
            return MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
