package be.vandenbroele.urlshortener.service;

import be.vandenbroele.urlshortener.model.ShortUrl;

import java.time.Instant;

/** Snapshot published after a short URL is persisted, so the ES indexer only sees committed rows. */
public record ShortUrlCreatedEvent(
        Long id,
        String originalUrl,
        String shortCode,
        long clickCount,
        Instant createdAt) {

    public static ShortUrlCreatedEvent of(ShortUrl url) {
        return new ShortUrlCreatedEvent(
                url.getId(), url.getOriginalUrl(), url.getShortCode(), url.getClickCount(), url.getCreatedAt());
    }
}
