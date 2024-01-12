package org.ctidath.app.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.ctidath.app.dto.MediaImage;
import org.ctidath.app.dto.WebsiteInfo;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class CrawlerDirectService {

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public WebsiteInfo crawl(String url) throws Exception {

        // Fetch HTML
        HttpRequest pageRequest = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0 (compatible; WebCrawler/1.0)")
                .GET()
                .build();

        HttpResponse<String> pageResponse =
                httpClient.send(pageRequest, HttpResponse.BodyHandlers.ofString());

        String html = pageResponse.body();
        Document doc = Jsoup.parse(html, url);

        List<MediaImage> media = new ArrayList<>();

        Elements images = doc.select("img");
        for (Element img : images) {

            String src = firstNonNull(
                    img.attr("data-src"),
                    img.attr("data-original"),
                    img.attr("data-lazy-src"),
                    img.attr("src")
            );

            if (src == null || src.isBlank()) {
                continue;
            }

            // Handle srcset (highest resolution = last entry)
            if (img.hasAttr("srcset")) {
                String[] candidates = img.attr("srcset").split(",");
                src = candidates[candidates.length - 1].trim().split(" ")[0];
            }

            URI imageUri = URI.create(doc.baseUri()).resolve(src);
            String filename = extractFilename(imageUri);

            try {
                HttpRequest imageRequest = HttpRequest.newBuilder()
                        .uri(imageUri)
                        .header("User-Agent", "Mozilla/5.0 (compatible; WebCrawler/1.0)")
                        .header("Referer", url)
                        .GET()
                        .build();

                HttpResponse<byte[]> imageResponse =
                        httpClient.send(imageRequest, HttpResponse.BodyHandlers.ofByteArray());

                if (imageResponse.statusCode() >= 200 && imageResponse.statusCode() < 300) {
                    media.add(new MediaImage(filename, imageResponse.body()));
                }
            } catch (Exception ignored) {
                // Skip broken or blocked images
            }
        }

        return new WebsiteInfo(
                url,
                html,
                media,
                Instant.now()
        );
    }

    private static String firstNonNull(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return null;
    }

    private static String extractFilename(URI uri) {
        String path = uri.getPath();
        if (path == null || path.isBlank()) {
            return "unknown";
        }
        int idx = path.lastIndexOf('/');
        return idx >= 0 ? path.substring(idx + 1) : path;
    }
}