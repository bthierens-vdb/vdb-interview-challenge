package be.vandenbroele.urlshortener.controller;

import be.vandenbroele.urlshortener.model.ShortUrl;
import be.vandenbroele.urlshortener.service.UrlShortenerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.net.URI;

/** Public redirect: GET /{code} -> 302 to the original URL. Regex keeps it from shadowing /api or static assets. */
@Controller
public class RedirectController {

    private final UrlShortenerService service;

    public RedirectController(UrlShortenerService service) {
        this.service = service;
    }

    @GetMapping("/{shortCode:[A-Za-z0-9]{6}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        ShortUrl url = service.resolve(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url.getOriginalUrl()))
                .build();
    }
}
