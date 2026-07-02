package com.codeandcubes.core.http;

import java.io.IOException;

public interface AssetLoader {

    byte[] load(String url) throws IOException;
}
