package com.codeandcubes.core.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Sha1HashTest {

    @Test
    void emptyStringMatchesKnownVector() {
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", Sha1Hash.hex(""));
    }

    @Test
    void abcMatchesKnownVector() {
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", Sha1Hash.hex("abc"));
    }
}
