
package com.mdelattre.music_network.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;

import java.awt.Desktop;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class SpotifyAuthenticationManager {

    private static final String AUTH_URL =
            "https://accounts.spotify.com/authorize";

    private static final String TOKEN_URL =
            "https://accounts.spotify.com/api/token";

    private final String clientId;
    private final String redirectUri;
    private final String scope;
    private final Path tokenFile;

    private final HttpClient httpClient;

    private String refreshToken;
    private String accessToken;
    private Instant accessTokenExpiry = Instant.EPOCH;

    // ---------------------------------------------------------
    // CONSTRUCTOR
    // ---------------------------------------------------------

    public SpotifyAuthenticationManager(
            String clientId,
            String redirectUri,
            String scope,
            Path tokenFile) throws IOException {

        this.clientId = clientId;
        this.redirectUri = redirectUri;
        this.scope = scope;
        this.tokenFile = tokenFile;

        this.httpClient = HttpClient.newHttpClient();

        log("INFO", "Initializing authentication manager");

        loadRefreshToken();

        log("INFO", "Authentication manager initialized");
    }

    // ---------------------------------------------------------
    // LOGGING
    // ---------------------------------------------------------

    private void log(String level, String message, Object... args) {
        System.out.printf(
                "[%s] [SpotifyAuth] [%s] %s%n",
                LocalDateTime.now(),
                level,
                String.format(message, args)
        );
    }

    // ---------------------------------------------------------
    // PUBLIC API
    // ---------------------------------------------------------

    public synchronized String getAccessToken() throws Exception {

        if (accessToken != null &&
                Instant.now().plusSeconds(60)
                        .isBefore(accessTokenExpiry)) {

            log("DEBUG", "Using cached access token");
            return accessToken;
        }

        log("INFO", "Access token expired or unavailable");

        if (refreshToken == null) {
            log("WARN", "No refresh token available");
            throw new IllegalStateException(
                    "Not authenticated. Call authorize() first.");
        }

        return refreshAccessToken();
    }

    public synchronized String authorize() throws Exception {

        log("INFO", "Starting Spotify authorization");

        String verifier = generateRandomString(64);
        String challenge = generateCodeChallenge(verifier);
        String state = generateRandomString(32);

        URI callbackUri = URI.create(redirectUri);

        if (!"127.0.0.1".equals(callbackUri.getHost())
                || callbackUri.getPort() < 1) {
            throw new IllegalArgumentException(
                    "Redirect URI must use 127.0.0.1 and an explicit port.");
        }

        String callbackPath = callbackUri.getPath();

        if (callbackPath == null || callbackPath.isEmpty()) {
            callbackPath = "/";
        }

        CompletableFuture<String> authorizationCode =
                new CompletableFuture<>();

        HttpServer server = HttpServer.create(
                new InetSocketAddress(
                        InetAddress.getByName("127.0.0.1"),
                        callbackUri.getPort()),
                0);

        server.createContext(callbackPath, exchange -> {

            try {
                log("INFO", "Authorization callback received");

                String query = exchange.getRequestURI().getRawQuery();
                Map<String, String> params = parseQuery(query);

                String returnedState = params.get("state");
                String error = params.get("error");
                String code = params.get("code");

                if (!state.equals(returnedState)) {

                    log("ERROR", "OAuth state mismatch");

                    authorizationCode.completeExceptionally(
                            new IOException("OAuth state mismatch."));

                } else if (error != null) {

                    log("ERROR", "Spotify authorization failed: %s", error);

                    authorizationCode.completeExceptionally(
                            new IOException(
                                    "Spotify authorization failed: " + error));

                } else if (code == null) {

                    log("ERROR", "Authorization code missing");

                    authorizationCode.completeExceptionally(
                            new IOException("Missing authorization code."));

                } else {

                    log("INFO", "Authorization code received");

                    authorizationCode.complete(code);
                }

                byte[] response = (
                        "<html><body>" +
                        "<h2>Spotify authorization completed.</h2>" +
                        "<p>You can close this browser window.</p>" +
                        "</body></html>"
                ).getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders().set(
                        "Content-Type", "text/html; charset=UTF-8");

                exchange.sendResponseHeaders(200, response.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response);
                }

            } catch (Exception e) {

                log("ERROR", "Callback error: %s", e.getMessage());

                authorizationCode.completeExceptionally(e);
                exchange.close();
            }
        });

        server.start();

        log("INFO", "Local callback server started on %s",
                redirectUri);

        try {

            String url = AUTH_URL +
                    "?client_id=" + encode(clientId) +
                    "&response_type=code" +
                    "&redirect_uri=" + encode(redirectUri) +
                    "&scope=" + encode(scope) +
                    "&code_challenge_method=S256" +
                    "&code_challenge=" + encode(challenge) +
                    "&state=" + encode(state);

            if (!Desktop.isDesktopSupported()) {
                throw new IOException("Desktop browser is unavailable.");
            }

            log("INFO", "Opening Spotify authorization page");

            Desktop.getDesktop().browse(URI.create(url));

            String code = authorizationCode.get(3, TimeUnit.MINUTES);

            log("INFO", "Authorization completed, exchanging code");

            return exchangeAuthorizationCode(code, verifier);

        } catch (Exception e) {

            log("ERROR", "Authorization failed: %s", e.getMessage());
            throw e;

        } finally {

            server.stop(0);
            log("INFO", "Local callback server stopped");
        }
    }

    public synchronized String getRefreshToken() {
        return refreshToken;
    }

    // ---------------------------------------------------------
    // TOKEN EXCHANGE
    // ---------------------------------------------------------

    private String exchangeAuthorizationCode(
            String code,
            String verifier) throws Exception {

        log("INFO", "Exchanging authorization code");

        String body =
                "client_id=" + encode(clientId) +
                "&grant_type=authorization_code" +
                "&code=" + encode(code) +
                "&redirect_uri=" + encode(redirectUri) +
                "&code_verifier=" + encode(verifier);

        JsonObject response = postTokenRequest(body);

        updateTokens(response);

        log("INFO", "Authorization token exchange successful");

        return accessToken;
    }

    private String refreshAccessToken() throws Exception {

        log("INFO", "Refreshing Spotify access token");

        String body =
                "client_id=" + encode(clientId) +
                "&grant_type=refresh_token" +
                "&refresh_token=" + encode(refreshToken);

        JsonObject response;

        try {

            response = postTokenRequest(body);

        } catch (IOException e) {

            if (e.getMessage().contains("invalid_grant")) {

                log("WARN", "Refresh token expired or revoked");

                refreshToken = null;
                accessToken = null;
                accessTokenExpiry = Instant.EPOCH;

                saveRefreshToken();

                throw new IOException(
                        "Spotify refresh token expired or revoked. " +
                        "Call authorize() again.", e);
            }

            log("ERROR", "Token refresh failed: %s", e.getMessage());
            throw e;
        }

        updateTokens(response);

        log("INFO", "Access token refreshed successfully");

        return accessToken;
    }

    private JsonObject postTokenRequest(String body) throws Exception {

        log("DEBUG", "Sending token request to Spotify");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(TOKEN_URL))
                .header(
                        "Content-Type",
                        "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        JsonObject json = JsonParser.parseString(
                response.body()).getAsJsonObject();

        if (response.statusCode() < 200 ||
                response.statusCode() >= 300) {

            String error = json.has("error")
                    ? json.get("error").getAsString()
                    : response.body();

            log("ERROR", "Spotify token request returned HTTP %d: %s",
                    response.statusCode(), error);

            throw new IOException(
                    "Spotify token request failed: " + error);
        }

        log("DEBUG", "Spotify token request successful");

        return json;
    }

    private void updateTokens(JsonObject response)
            throws IOException {

        accessToken = response.get("access_token").getAsString();

        int expiresIn = response.get("expires_in").getAsInt();

        accessTokenExpiry = Instant.now().plusSeconds(expiresIn);

        if (response.has("refresh_token") &&
                !response.get("refresh_token").isJsonNull()) {

            refreshToken =
                    response.get("refresh_token").getAsString();

            saveRefreshToken();
        }

        log("INFO", "Access token updated; expires at %s",
                accessTokenExpiry);
    }

    // ---------------------------------------------------------
    // PKCE
    // ---------------------------------------------------------

    private static String generateRandomString(int byteCount) {

        byte[] bytes = new byte[byteCount];

        new SecureRandom().nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private static String generateCodeChallenge(String verifier)
            throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hash = digest.digest(
                verifier.getBytes(StandardCharsets.US_ASCII));

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(hash);
    }

    // ---------------------------------------------------------
    // PERSISTENCE
    // ---------------------------------------------------------

    private void loadRefreshToken() throws IOException {

        if (!Files.exists(tokenFile)) {
            log("INFO", "No saved refresh token found");
            return;
        }

        Properties properties = new Properties();

        try (InputStream in = Files.newInputStream(tokenFile)) {
            properties.load(in);
        }

        refreshToken = properties.getProperty("refresh_token");

        if (refreshToken != null && !refreshToken.isEmpty()) {
            log("INFO", "Refresh token loaded successfully");
        } else {
            log("WARN", "Token file exists but contains no refresh token");
        }
    }

    private void saveRefreshToken() throws IOException {

        if (refreshToken == null) {

            Files.deleteIfExists(tokenFile);

            log("INFO", "Refresh token file deleted");
            return;
        }

        Path parent = tokenFile.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Properties properties = new Properties();
        properties.setProperty("refresh_token", refreshToken);

        try (OutputStream out = Files.newOutputStream(tokenFile)) {
            properties.store(out, "Spotify authentication");
        }

        log("INFO", "Refresh token saved to %s", tokenFile);
    }

    // ---------------------------------------------------------
    // URL HELPERS
    // ---------------------------------------------------------

    private static String encode(String value) {

        return URLEncoder.encode(
                value, StandardCharsets.UTF_8);
    }

    private static Map<String, String> parseQuery(String query) {

        Map<String, String> params = new HashMap<>();

        if (query == null) {
            return params;
        }

        for (String pair : query.split("&")) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                    parts[0], StandardCharsets.UTF_8);

            String value = parts.length > 1
                    ? URLDecoder.decode(
                            parts[1], StandardCharsets.UTF_8)
                    : "";

            params.put(key, value);
        }

        return params;
    }
}
