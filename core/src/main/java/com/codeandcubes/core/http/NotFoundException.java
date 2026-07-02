package com.codeandcubes.core.http;

import java.io.IOException;

public final class NotFoundException extends IOException {

    public NotFoundException(String url) {
        super("404 Not Found: " + url);
    }
}
