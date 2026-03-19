package com.demo.search.service;

import java.util.Map;

public interface IndexService {

    boolean createIndex(String indexName);

    boolean deleteIndex(String indexName);

    boolean indexExists(String indexName);

    void recreateIndex(String indexName);

    void initAllIndices();

    Map<String, Object> getIndexInfo(String indexName);
}
