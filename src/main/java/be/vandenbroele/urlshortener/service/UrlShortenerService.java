package be.vandenbroele.urlshortener.service;

import be.vandenbroele.urlshortener.model.ShortUrl;

import java.util.List;

public interface UrlShortenerService {

    ShortUrl create(String originalUrl);

    List<ShortUrl> findAll();

    ShortUrl findById(Long id);

    ShortUrl update(Long id, String originalUrl);

    void delete(Long id);

    /** Resolves a short code to its target and records the visit. */
    ShortUrl resolve(String shortCode);
}
