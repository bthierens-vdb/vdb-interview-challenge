package be.vandenbroele.urlshortener.controller;

import be.vandenbroele.urlshortener.dto.UrlRequest;
import be.vandenbroele.urlshortener.dto.UrlResponse;
import be.vandenbroele.urlshortener.model.ShortUrl;
import be.vandenbroele.urlshortener.service.UrlShortenerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/urls")
public class UrlController {

    private final UrlShortenerService service;

    public UrlController(UrlShortenerService service) {
        this.service = service;
    }

    @GetMapping
    public List<UrlResponse> list() {
        return service.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public UrlResponse get(@PathVariable Long id) {
        return toResponse(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UrlResponse create(@Valid @RequestBody UrlRequest request) {
        return toResponse(service.create(request.originalUrl()));
    }

    @PutMapping("/{id}")
    public UrlResponse update(@PathVariable Long id, @Valid @RequestBody UrlRequest request) {
        return toResponse(service.update(id, request.originalUrl()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private UrlResponse toResponse(ShortUrl url) {
        String shortUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/{code}")
                .buildAndExpand(url.getShortCode())
                .toUriString();
        return UrlResponse.from(url, shortUrl);
    }
}
