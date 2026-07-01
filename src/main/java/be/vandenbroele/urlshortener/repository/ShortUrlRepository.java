package be.vandenbroele.urlshortener.repository;

import be.vandenbroele.urlshortener.model.ShortUrl;
import java.util.Optional;
import org.springframework.data.repository.Repository;

public interface ShortUrlRepository extends Repository<ShortUrl, Long> {

    Optional<ShortUrl> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);
}
