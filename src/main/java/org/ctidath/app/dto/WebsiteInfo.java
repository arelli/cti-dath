package org.ctidath.app.dto;

import java.time.Instant;
import java.util.List;

public class WebsiteInfo {
    private final String url;
    private final String html;
    private final List<MediaImage> media;
    private final Instant dateCrawled;

    public WebsiteInfo(String url, String html, List<MediaImage> media, Instant dateCrawled) {
        this.url = url;
        this.html = html;
        this.media = media;
        this.dateCrawled = dateCrawled;
    }

    public String getUrl() { return url; }
    public String getHtml() { return html; }
    public List<MediaImage> getMedia() { return media; }
    public Instant getDateCrawled() { return dateCrawled; }
}