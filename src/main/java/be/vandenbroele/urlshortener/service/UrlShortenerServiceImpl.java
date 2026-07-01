package be.vandenbroele.urlshortener.service;

import be.vandenbroele.urlshortener.model.ShortUrl;
import be.vandenbroele.urlshortener.repository.ShortUrlRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Primary
@Transactional
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private static final int MAX_CODE_ATTEMPTS = 5;

    private final ShortUrlRepository repository;
    private final ApplicationEventPublisher events;

    public UrlShortenerServiceImpl(ShortUrlRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Override
    public ShortUrl create(String originalUrl) {
        ShortUrl url = new ShortUrl();
        url.setOriginalUrl(originalUrl);
        url.setShortCode(uniqueCode());
        ShortUrl saved = repository.save(url);
        events.publishEvent(ShortUrlCreatedEvent.of(saved)); // indexed to ES after this tx commits
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShortUrl> findAll() {
        return repository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public ShortUrl findById(Long id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @Override
    public ShortUrl update(Long id, String originalUrl) {
        ShortUrl url = repository.findById(id).orElseThrow(() -> notFound(id));
        url.setOriginalUrl(originalUrl);
        return repository.save(url);
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
    }

    @Override
    public ShortUrl resolve(String shortCode) {
        ShortUrl url = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown short code: " + shortCode));
        url.setClickCount(url.getClickCount() + 1); // flushed by JPA dirty checking within this tx
        return url;
    }

    private String uniqueCode() {
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            String code = ShortCodes.random();
            if (!repository.existsByShortCode(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Could not generate a unique short code after " + MAX_CODE_ATTEMPTS + " attempts");
    }

    private ResponseStatusException notFound(Long id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No short URL with id " + id);
    }
}
