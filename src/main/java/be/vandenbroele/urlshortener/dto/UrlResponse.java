package be.vandenbroele.urlshortener.dto;

import be.vandenbroele.urlshortener.model.ShortUrl;

import java.time.Instant;

public record UrlResponse(
        Long id,
        String originalUrl,
        String shortCode,
        String shortUrl,
        long clickCount,
        Instant createdAt) {

    /** @param shortUrl fully-qualified redirect link, built from the current request's base URL. */
    public static UrlResponse from(ShortUrl url, String shortUrl) {
        return new UrlResponse(
                url.getId(),
                url.getOriginalUrl(),
                url.getShortCode(),
                shortUrl,
                url.getClickCount(),
                url.getCreatedAt());
    }
}
