package be.vandenbroele.urlshortener.config;

import co.elastic.clients.json.JsonpMapper;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ElasticsearchConfig {

    /**
     * Back the Elasticsearch client's JSON serialization with the app's ObjectMapper, which has the
     * JavaTimeModule registered. Boot's default JsonpMapper uses a bare ObjectMapper that cannot
     * serialize {@code Instant} (createdAt), so DSL {@code document(...)} indexing would fail.
     * Declaring this bean makes Boot's @ConditionalOnMissingBean default back off.
     * copy() so we don't mutate the shared web ObjectMapper.
     */
    @Bean
    JsonpMapper jsonpMapper(ObjectMapper objectMapper) {
        return new JacksonJsonpMapper(objectMapper.copy());
    }
}
