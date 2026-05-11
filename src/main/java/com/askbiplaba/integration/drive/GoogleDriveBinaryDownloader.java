package com.askbiplaba.integration.drive;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class GoogleDriveBinaryDownloader {

    private static final Logger log = LoggerFactory.getLogger(GoogleDriveBinaryDownloader.class);

    private static final Pattern CONFIRM_PATTERN = Pattern.compile("confirm=([0-9A-Za-z_-]+)");

    private static final String BROWSER_USER_AGENT =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) "
                    + "Chrome/120.0.0.0 Safari/537.36";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .connectTimeout(Duration.ofSeconds(45))
            .build();

    public byte[] downloadByFileId(String fileId) {
        if (fileId == null || fileId.isBlank()) {
            throw new IllegalArgumentException("Google Drive file id is required");
        }
        String id = fileId.strip();

        List<String> initialUrls = List.of(
                "https://drive.google.com/uc?export=download&id=" + id,
                "https://drive.usercontent.google.com/download?id=" + id + "&export=download"
        );

        for (String url : initialUrls) {
            byte[] first = getBytesOrNull(url);
            if (first == null || first.length == 0) {
                log.warn("Drive returned empty body for {}; trying next strategy if any", url);
                continue;
            }
            if (looksLikePdf(first)) {
                return first;
            }
            String html = new String(first, StandardCharsets.UTF_8);
            Matcher m = CONFIRM_PATTERN.matcher(html);
            if (m.find()) {
                String confirm = m.group(1);
                String confirmUrl = "https://drive.google.com/uc?export=download&id=" + id + "&confirm=" + confirm;
                log.info("Drive interstitial detected; retrying with confirm=…");
                byte[] second = getBytesOrNull(confirmUrl);
                if (second != null && looksLikePdf(second)) {
                    return second;
                }
                String altConfirm = "https://drive.usercontent.google.com/download?id=" + id
                        + "&export=download&confirm=" + confirm;
                byte[] third = getBytesOrNull(altConfirm);
                if (third != null && looksLikePdf(third)) {
                    return third;
                }
            }
        }

        throw new IllegalStateException(
                "Could not download PDF from Google Drive (file id " + id + "). "
                        + "Share the file as “Anyone with the link” can view, ensure it is a PDF, "
                        + "and check logs. If it still fails, download the PDF manually into "
                        + "your sync folder as resume.md (text) or use a direct hosting URL.");
    }

    private byte[] getBytesOrNull(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofMinutes(2))
                    .header("User-Agent", BROWSER_USER_AGENT)
                    .header("Accept", "*/*")
                    .GET()
                    .build();

            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            int code = response.statusCode();
            byte[] body = response.body();
            if (code >= 400) {
                String snippet = body != null && body.length > 0
                        ? new String(body, 0, Math.min(body.length, 400), StandardCharsets.UTF_8)
                        : "";
                log.warn("Drive HTTP {} for {} — snippet: {}", code, url, snippet);
                return null;
            }
            if (body == null || body.length == 0) {
                log.warn("Drive returned status {} but empty body for {}", code, url);
                return null;
            }
            return body;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while downloading from Drive", e);
        } catch (IOException e) {
            log.warn("Drive request failed for {}: {}", url, e.getMessage());
            return null;
        }
    }

    private static boolean looksLikePdf(byte[] data) {
        if (data == null || data.length < 5) {
            return false;
        }
        return data[0] == '%' && data[1] == 'P' && data[2] == 'D' && data[3] == 'F';
    }
}
