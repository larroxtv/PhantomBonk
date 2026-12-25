package dev.larrox.phantomBonk.service;

import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Logger;

public final class UpdateChecker {
    private static final URI LATEST = URI.create("https://api.github.com/repos/larroxtv/PhantomBonk/releases/latest");

    private UpdateChecker() {}

    public static void check(String installed, Logger logger) {
        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()) {
            HttpRequest request = HttpRequest.newBuilder(LATEST)
                    .header("User-Agent", "PhantomBonk/" + installed)
                    .timeout(Duration.ofSeconds(10)).build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("GitHub HTTP " + response.statusCode());
            }
            String tag = JsonParser.parseString(response.body()).getAsJsonObject().get("tag_name").getAsString();
            if (isNewer(tag, installed)) {
                logger.info("PhantomBonk " + tag + " is available (installed " + installed
                        + "). https://github.com/larroxtv/PhantomBonk/releases/tag/" + tag);
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException error) {
            logger.warning("Could not check for updates: " + error.getMessage());
        }
    }

    static boolean isNewer(String tag, String installed) {
        if (!tag.matches("v?[0-9]+(\\.[0-9]+)*")) return false;
        String[] latest = tag.replaceFirst("^v", "").split("\\.");
        String[] current = installed.split("\\.");
        for (int i = 0; i < Math.max(latest.length, current.length); i++) {
            int a = i < latest.length ? Integer.parseInt(latest[i]) : 0;
            int b = i < current.length ? Integer.parseInt(current[i]) : 0;
            if (a != b) return a > b;
        }
        return false;
    }
}
