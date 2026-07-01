package be.vandenbroele.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

/** Payload for both create and update — both only carry the target URL. */
public record UrlRequest(

        @NotBlank(message = "originalUrl is required")
        @Size(max = 2048, message = "originalUrl must be at most 2048 characters")
        @URL(message = "originalUrl must be a valid http(s) URL")
        String originalUrl) {
}
