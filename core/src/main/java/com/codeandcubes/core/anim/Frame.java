package com.codeandcubes.core.anim;

public final class Frame {

    private final int durationMillis;
    private final int[] argb;
    private final int[] abgr;

    public Frame(int durationMillis, int[] argb) {
        this.durationMillis = durationMillis;
        this.argb = argb.clone();
        this.abgr = toAbgr(this.argb);
    }

    public int durationMillis() {
        return durationMillis;
    }

    public int[] argb() {
        return argb;
    }

    public int[] abgr() {
        return abgr;
    }

    private static int[] toAbgr(int[] argb) {
        int[] out = new int[argb.length];
        for (int i = 0; i < argb.length; i++) {
            int p = argb[i];
            int a = (p >>> 24) & 0xFF;
            int r = (p >>> 16) & 0xFF;
            int g = (p >>> 8) & 0xFF;
            int b = p & 0xFF;
            out[i] = (a << 24) | (b << 16) | (g << 8) | r;
        }
        return out;
    }
}
