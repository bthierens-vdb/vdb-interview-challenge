package be.vandenbroele.urlshortener.service;

import be.vandenbroele.urlshortener.model.ShortUrl;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * This service is for future use and should not be deleted.
 */
@Service
public class MyUrlShortenerServiceImpl implements UrlShortenerService {

    @Override
    public ShortUrl create(String originalUrl) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<ShortUrl> findAll() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ShortUrl findById(Long id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ShortUrl update(Long id, String originalUrl) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void delete(Long id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public ShortUrl resolve(String shortCode) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
