package com.askbiplaba.integration.portfolio;

import com.askbiplaba.config.DataSyncProperties;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.net.URI;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import static com.askbiplaba.config.DataSyncConfig.EXTERNAL_WEB_CLIENT;

@Component
public class PortfolioSiteFetcher {

    private final WebClient externalWebClient;

    public PortfolioSiteFetcher(@Qualifier(EXTERNAL_WEB_CLIENT) WebClient externalWebClient) {
        this.externalWebClient = externalWebClient;
    }

    public String fetchPlainText(String pageUrl, DataSyncProperties props) {
        if (pageUrl == null || pageUrl.isBlank()) {
            throw new IllegalArgumentException("datasync.portfolio-url is required");
        }
        String seed = pageUrl.strip();
        URI seedUri = URI.create(seed);
        String host = seedUri.getHost();
        if (host == null) {
            throw new IllegalStateException("Invalid portfolio URL: " + seed);
        }
        String hostLower = host.toLowerCase(Locale.ROOT);

        int maxPages = Math.max(1, Math.min(40, props.getPortfolioMaxPages()));
        long delayMs = Math.max(0, props.getPortfolioRequestDelayMs());

        Set<String> visited = new HashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(canonicalUrl(seed));

        StringBuilder corpus = new StringBuilder();
        corpus.append("# Portfolio crawl\n\n");
        corpus.append("**Seed:** ").append(seed).append("\n\n");

        int pages = 0;
        while (!queue.isEmpty() && pages < maxPages) {
            String url = queue.removeFirst();
            if (visited.contains(url)) {
                continue;
            }
            visited.add(url);

            String html;
            try {
                html = externalWebClient.get()
                        .uri(URI.create(url))
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
            } catch (Exception e) {
                corpus.append("## ").append(url).append("\n\n_Fetch failed: ").append(e.getMessage()).append("_\n\n");
                continue;
            }

            if (html == null || html.isBlank()) {
                continue;
            }

            corpus.append("## Page: ").append(url).append("\n\n");
            corpus.append(htmlToStructuredText(html));
            corpus.append("\n\n---\n\n");
            pages++;

            if (pages < maxPages) {
                for (String next : extractSameHostLinks(html, url, hostLower)) {
                    if (!visited.contains(next) && !queue.contains(next)) {
                        queue.addLast(next);
                    }
                }
            }

            if (delayMs > 0 && pages < maxPages && !queue.isEmpty()) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        corpus.append("\n> Crawled ").append(pages).append(" page(s); max ").append(maxPages)
                .append(" (`datasync.portfolio-max-pages`).\n");
        return corpus.toString();
    }

    private static String htmlToStructuredText(String html) {
        Document doc = Jsoup.parse(html);
        doc.select("script, style, noscript, svg").remove();

        StringBuilder sb = new StringBuilder();
        for (Element h : doc.select("h1,h2,h3")) {
            int level = Integer.parseInt(h.tagName().substring(1));
            sb.append("#".repeat(level)).append(" ").append(h.text().strip()).append("\n\n");
        }
        String bodyText = doc.body() != null ? doc.body().text() : doc.text();
        bodyText = bodyText.strip();
        if (!bodyText.isEmpty()) {
            sb.append(bodyText).append("\n");
        }
        return sb.toString();
    }

    private Set<String> extractSameHostLinks(String html, String baseUrl, String hostLower) {
        Document doc = Jsoup.parse(html, baseUrl);
        Elements anchors = doc.select("a[href]");
        Set<String> out = new HashSet<>();
        for (Element a : anchors) {
            String abs = a.attr("abs:href");
            if (abs == null || abs.isBlank()) {
                continue;
            }
            if (abs.startsWith("mailto:") || abs.startsWith("tel:") || abs.startsWith("javascript:")) {
                continue;
            }
            URI u;
            try {
                u = URI.create(abs);
            } catch (IllegalArgumentException e) {
                continue;
            }
            if (u.getHost() == null) {
                continue;
            }
            if (!u.getHost().equalsIgnoreCase(hostLower)) {
                continue;
            }
            if (isSkippedAssetPath(u.getPath())) {
                continue;
            }
            out.add(canonicalUrl(abs));
        }
        return out;
    }

    private static boolean isSkippedAssetPath(String path) {
        if (path == null) {
            return true;
        }
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".gif") || lower.endsWith(".webp") || lower.endsWith(".svg")
                || lower.endsWith(".ico") || lower.endsWith(".css") || lower.endsWith(".js")
                || lower.endsWith(".woff") || lower.endsWith(".woff2") || lower.endsWith(".ttf")
                || lower.endsWith(".mp4") || lower.endsWith(".webm") || lower.endsWith(".pdf")
                || lower.endsWith(".zip");
    }

    private static String canonicalUrl(String url) {
        try {
            URI u = URI.create(url.strip());
            String scheme = u.getScheme();
            String host = u.getHost();
            int port = u.getPort();
            String path = u.getPath() == null || u.getPath().isEmpty() ? "/" : u.getPath();
            if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }
            StringBuilder sb = new StringBuilder();
            sb.append(scheme).append("://").append(host);
            if (port > 0 && !((scheme.equals("http") && port == 80) || (scheme.equals("https") && port == 443))) {
                sb.append(":").append(port);
            }
            sb.append(path);
            if (u.getQuery() != null) {
                sb.append("?").append(u.getQuery());
            }
            return sb.toString();
        } catch (Exception e) {
            return url.strip();
        }
    }
}
