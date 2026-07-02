package com.codeandcubes.core.image;

public enum ImageFormat {

    PNG,
    GIF,
    APNG,
    UNKNOWN;

    public static ImageFormat sniff(byte[] data) {
        if (data == null || data.length < 8) {
            return UNKNOWN;
        }
        if (isGif(data)) {
            return GIF;
        }
        if (isPng(data)) {
            return hasAnimationControl(data) ? APNG : PNG;
        }
        return UNKNOWN;
    }

    private static boolean isGif(byte[] d) {
        return d.length >= 6
                && d[0] == 'G' && d[1] == 'I' && d[2] == 'F'
                && d[3] == '8' && (d[4] == '7' || d[4] == '9') && d[5] == 'a';
    }

    private static boolean isPng(byte[] d) {
        return d.length >= 8
                && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G'
                && (d[4] & 0xFF) == 0x0D && (d[5] & 0xFF) == 0x0A
                && (d[6] & 0xFF) == 0x1A && (d[7] & 0xFF) == 0x0A;
    }

    private static boolean hasAnimationControl(byte[] d) {
        int p = 8;
        while (p + 8 <= d.length) {
            long len = ((long) (d[p] & 0xFF) << 24) | ((d[p + 1] & 0xFF) << 16)
                    | ((d[p + 2] & 0xFF) << 8) | (d[p + 3] & 0xFF);
            int t0 = d[p + 4] & 0xFF;
            int t1 = d[p + 5] & 0xFF;
            int t2 = d[p + 6] & 0xFF;
            int t3 = d[p + 7] & 0xFF;
            if (t0 == 'a' && t1 == 'c' && t2 == 'T' && t3 == 'L') {
                return true;
            }
            if (t0 == 'I' && t1 == 'D' && t2 == 'A' && t3 == 'T') {
                return false;
            }
            if (len < 0 || len > d.length) {
                return false;
            }
            p += 12 + (int) len;
        }
        return false;
    }
}
