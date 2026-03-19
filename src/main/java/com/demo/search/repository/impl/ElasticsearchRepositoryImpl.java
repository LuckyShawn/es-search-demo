package com.demo.search.repository.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import com.demo.search.exception.SearchException;
import com.demo.search.repository.ElasticsearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ElasticsearchRepositoryImpl<T> implements ElasticsearchRepository<T> {

    private final ElasticsearchClient client;

    @Override
    public void index(String indexName, String id, T document) {
        try {
            IndexResponse response = client.index(i -> i
                    .index(indexName)
                    .id(id)
                    .document(document)
                    .refresh(co.elastic.clients.elasticsearch._types.Refresh.WaitFor)
            );
            log.debug("Indexed document {}/{}, result: {}", indexName, id, response.result());
        } catch (Exception e) {
            throw new SearchException("Failed to index document " + indexName + "/" + id, e);
        }
    }

    @Override
    public Optional<T> getById(String indexName, String id, Class<T> clazz) {
        try {
            GetResponse<T> response = client.get(g -> g
                    .index(indexName)
                    .id(id), clazz);
            if (response.found()) {
                return Optional.ofNullable(response.source());
            }
            return Optional.empty();
        } catch (Exception e) {
            throw new SearchException("Failed to get document " + indexName + "/" + id, e);
        }
    }

    @Override
    public void update(String indexName, String id, T document) {
        try {
            client.update(u -> u
                    .index(indexName)
                    .id(id)
                    .doc(document)
                    .docAsUpsert(true)
                    .refresh(co.elastic.clients.elasticsearch._types.Refresh.WaitFor),
                    Object.class
            );
            log.debug("Updated document {}/{}", indexName, id);
        } catch (Exception e) {
            throw new SearchException("Failed to update document " + indexName + "/" + id, e);
        }
    }

    @Override
    public void delete(String indexName, String id) {
        try {
            DeleteResponse response = client.delete(d -> d
                    .index(indexName)
                    .id(id)
                    .refresh(co.elastic.clients.elasticsearch._types.Refresh.WaitFor)
            );
            log.debug("Deleted document {}/{}, result: {}", indexName, id, response.result());
        } catch (Exception e) {
            throw new SearchException("Failed to delete document " + indexName + "/" + id, e);
        }
    }

    @Override
    public BulkResponse bulkIndex(String indexName, List<T> documents, Function<T, String> idExtractor) {
        try {
            List<BulkOperation> operations = documents.stream()
                    .map(doc -> BulkOperation.of(op -> op
                            .index(idx -> idx
                                    .index(indexName)
                                    .id(idExtractor.apply(doc))
                                    .document(doc)
                            )
                    ))
                    .collect(Collectors.toList());

            BulkResponse response = client.bulk(b -> b.operations(operations));

            if (response.errors()) {
                response.items().stream()
                        .filter(item -> item.error() != null)
                        .forEach(item -> log.error("Bulk index error for {}: {}",
                                item.id(), item.error().reason()));
            }

            // Refresh after bulk
            client.indices().refresh(r -> r.index(indexName));
            log.info("Bulk indexed {} documents to '{}', errors: {}", documents.size(), indexName, response.errors());
            return response;
        } catch (Exception e) {
            throw new SearchException("Failed to bulk index to " + indexName, e);
        }
    }
}
