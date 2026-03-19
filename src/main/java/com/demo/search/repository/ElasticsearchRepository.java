package com.demo.search.repository;

import co.elastic.clients.elasticsearch.core.BulkResponse;

import java.util.List;
import java.util.Optional;

public interface ElasticsearchRepository<T> {

    void index(String indexName, String id, T document);

    Optional<T> getById(String indexName, String id, Class<T> clazz);

    void update(String indexName, String id, T document);

    void delete(String indexName, String id);

    BulkResponse bulkIndex(String indexName, List<T> documents, java.util.function.Function<T, String> idExtractor);
}
