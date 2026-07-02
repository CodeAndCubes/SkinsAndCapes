package com.codeandcubes.core.anim;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FrameTest {

    @Test
    void mutatingSourceArrayDoesNotAffectFrame() {
        int[] argb = {0xFF112233};
        Frame frame = new Frame(0, argb);
        argb[0] = 0x00000000;
        assertEquals(0xFF112233, frame.argb()[0]);
        assertEquals(0xFF332211, frame.abgr()[0]);
    }

    @Test
    void argbIsConvertedToAbgrSwappingRedAndBlue() {
        Frame frame = new Frame(50, new int[]{0xFF112233, 0x80445566});
        assertArrayEquals(new int[]{0xFF332211, 0x80665544}, frame.abgr());
    }

    @Test
    void argbIsPreserved() {
        int[] argb = new int[]{0x00ABCDEF};
        Frame frame = new Frame(0, argb);
        assertArrayEquals(argb, frame.argb());
    }
}
