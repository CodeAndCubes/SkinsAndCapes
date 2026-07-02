package com.codeandcubes.core.image;

public final class TestBytes {

    private TestBytes() {
    }

    public static byte[] hex(String hex) {
        int len = hex.length() / 2;
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            int hi = Character.digit(hex.charAt(i * 2), 16);
            int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
            out[i] = (byte) ((hi << 4) | lo);
        }
        return out;
    }

    public static byte[] twoFrameGif() {
        return hex(
                "474946383961"
                        + "01000100800000"
                        + "FF0000"
                        + "0000FF"
                        + "21F904000A000000"
                        + "2C000000000100010000"
                        + "0202440100"
                        + "21F9040014000000"
                        + "2C000000000100010000"
                        + "02024C0100"
                        + "3B");
    }

    public static byte[] twoFrameGifLooping() {
        return hex(
                "474946383961"
                        + "01000100800000"
                        + "FF0000"
                        + "0000FF"
                        + "21FF0B4E45545343415045322E300301000000"
                        + "21F904000A000000"
                        + "2C000000000100010000"
                        + "0202440100"
                        + "21F9040014000000"
                        + "2C000000000100010000"
                        + "02024C0100"
                        + "3B");
    }

    public static byte[] truncatedGif() {
        return hex("474946383961" + "01000100800000" + "FF0000" + "0000FF" + "2C0000");
    }
}
