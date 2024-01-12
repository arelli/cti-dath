package org.ctidath.app.dto;

import java.time.Instant;

public record CrawlResponse(
        String url,
        int imageCount,
        Instant dateCrawled
) {
}