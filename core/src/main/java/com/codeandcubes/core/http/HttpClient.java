package com.codeandcubes.core.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

public final class HttpClient {

    private static final int MAX_REDIRECTS = 5;
    private static final int MAX_BODY_BYTES = 16 * 1024 * 1024;

    private final String userAgent;
    private final int connectTimeoutMillis;
    private final int readTimeoutMillis;

    public HttpClient(String userAgent) {
        this(userAgent, 8000, 8000);
    }

    public HttpClient(String userAgent, int connectTimeoutMillis, int readTimeoutMillis) {
        this.userAgent = (userAgent == null || userAgent.isEmpty()) ? "SkinsAndCapes" : userAgent;
        this.connectTimeoutMillis = connectTimeoutMillis;
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public byte[] getBytes(String urlString) throws IOException {
        String current = urlString;
        for (int redirect = 0; redirect <= MAX_REDIRECTS; redirect++) {
            HttpURLConnection conn = open(current);
            try {
                int code = conn.getResponseCode();
                if (code >= 300 && code < 400) {
                    String location = conn.getHeaderField("Location");
                    if (location == null) {
                        throw new IOException("redirect without Location: " + current);
                    }
                    current = new URL(new URL(current), location).toString();
                    continue;
                }
                if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                    throw new NotFoundException(urlString);
                }
                if (code < 200 || code >= 300) {
                    throw new IOException("HTTP " + code + " for " + current);
                }
                try (InputStream in = conn.getInputStream()) {
                    return readAll(in);
                }
            } finally {
                conn.disconnect();
            }
        }
        throw new IOException("too many redirects: " + urlString);
    }

    public String getText(String urlString) throws IOException {
        return new String(getBytes(urlString), StandardCharsets.UTF_8);
    }

    private HttpURLConnection open(String urlString) throws IOException {
        URL url = new URL(urlString);
        String protocol = url.getProtocol();
        if (!"http".equalsIgnoreCase(protocol) && !"https".equalsIgnoreCase(protocol)) {
            throw new IOException("unsupported protocol: " + protocol);
        }
        URLConnection raw = url.openConnection();
        if (!(raw instanceof HttpURLConnection)) {
            throw new IOException("non-http connection: " + urlString);
        }
        HttpURLConnection conn = (HttpURLConnection) raw;
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(connectTimeoutMillis);
        conn.setReadTimeout(readTimeoutMillis);
        conn.setRequestProperty("User-Agent", userAgent);
        conn.setRequestProperty("Accept", "image/png,image/gif,image/*,application/json,text/plain,*/*");
        return conn;
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int n;
        while ((n = in.read(buffer)) != -1) {
            total += n;
            if (total > MAX_BODY_BYTES) {
                throw new IOException("response body exceeds " + MAX_BODY_BYTES + " bytes");
            }
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }
}
