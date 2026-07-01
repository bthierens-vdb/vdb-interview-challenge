package be.vandenbroele.urlshortener.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Indexes created short URLs into Elasticsearch using the fluent Java DSL: the request is built with
 * the typed builder and the document is serialized by the client's JsonpMapper (Jackson).
 */
@Component
public class ElasticsearchUrlIndexer {

    private static final Logger log = LoggerFactory.getLogger(ElasticsearchUrlIndexer.class);
    private static final String INDEX = "short_urls";

    private final ElasticsearchClient esClient;

    public ElasticsearchUrlIndexer(ElasticsearchClient esClient) {
        this.esClient = esClient;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onShortUrlCreated(ShortUrlCreatedEvent event) {
        try {
            esClient.index(i -> i
                    .index(INDEX)
                    .id(Long.toString(event.id()))
                    .document(event));
            log.info("Indexed short URL '{}' (id {}) into Elasticsearch index '{}'", event.shortCode(), event.id(), INDEX);
        } catch (Exception ex) {
            // ponytail: best-effort — MySQL is the source of truth, ES is a secondary index.
            // A create that already committed must not fail on an ES hiccup; a reindex job can backfill.
            log.warn("Elasticsearch indexing failed for short URL '{}': {}", event.shortCode(), ex.toString());
        }
    }
}
