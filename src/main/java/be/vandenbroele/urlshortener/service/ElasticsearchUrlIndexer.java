package be.vandenbroele.urlshortener.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.json.JsonData;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Indexes created short URLs into Elasticsearch using a JSON document template.
 */
@Component
public class ElasticsearchUrlIndexer {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchUrlIndexer.class);
    private static final String INDEX = "short_urls";
    private static final Pattern TOKEN = Pattern.compile("\\$\\{(\\w+)}");

    private final ElasticsearchClient esClient;
    private final ObjectMapper objectMapper;
    private final String template;

    public ElasticsearchUrlIndexer(ElasticsearchClient esClient, ObjectMapper objectMapper) {
        this.esClient = esClient;
        this.objectMapper = objectMapper;
        this.template = loadTemplate();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onShortUrlCreated(ShortUrlCreatedEvent event) {
        try {
            String json = render(event);
            IndexRequest<JsonData> request = IndexRequest.of(b -> b
                    .index(INDEX)
                    .id(Long.toString(event.id()))
                    .withJson(new StringReader(json)));
            esClient.index(request);
            log.info("Indexed short URL '{}' (id {}) into Elasticsearch index '{}'", event.shortCode(), event.id(), INDEX);
        } catch (Exception ex) {
            // ponytail: best-effort — MySQL is the source of truth, ES is a secondary index.
            // A create that already committed must not fail on an ES hiccup; a reindex job can backfill.
            log.warn("Elasticsearch indexing failed for short URL '{}': {}", event.shortCode(), ex.toString());
        }
    }

    /** Fills the template in a single pass. Values are JSON-encoded, so a URL with quotes stays valid JSON. */
    private String render(ShortUrlCreatedEvent event) throws IOException {
        Map<String, String> values = Map.of(
                "id", Long.toString(event.id()),
                "originalUrl", objectMapper.writeValueAsString(event.originalUrl()),
                "shortCode", objectMapper.writeValueAsString(event.shortCode()),
                "clickCount", Long.toString(event.clickCount()),
                "createdAt", objectMapper.writeValueAsString(event.createdAt().toString()));

        Matcher matcher = TOKEN.matcher(template);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String value = values.get(matcher.group(1));
            if (value == null) {
                throw new IllegalStateException("No value bound for template token ${" + matcher.group(1) + "}");
            }
            matcher.appendReplacement(out, Matcher.quoteReplacement(value));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    private static String loadTemplate() {
        try {
            return new ClassPathResource("elasticsearch/short-url-document.json")
                    .getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load Elasticsearch document template", e);
        }
    }
}
