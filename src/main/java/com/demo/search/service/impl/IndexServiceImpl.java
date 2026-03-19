package com.demo.search.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.cat.IndicesResponse;
import co.elastic.clients.elasticsearch.indices.CreateIndexResponse;
import com.demo.search.exception.SearchException;
import com.demo.search.index.IndexDefinition;
import com.demo.search.service.IndexService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class IndexServiceImpl implements IndexService {

    private final ElasticsearchClient client;
    private final List<IndexDefinition> indexDefinitions;

    @Override
    public boolean createIndex(String indexName) {
        try {
            IndexDefinition definition = findDefinition(indexName);
            String settings = loadResource(definition.getSettingsResource());
            String mappings = loadResource(definition.getMappingResource());

            CreateIndexResponse response = client.indices().create(c -> c
                    .index(indexName)
                    .settings(s -> s.withJson(new StringReader(settings)))
                    .mappings(m -> m.withJson(new StringReader(mappings)))
            );

            log.info("Index '{}' created, acknowledged: {}", indexName, response.acknowledged());
            return response.acknowledged();
        } catch (Exception e) {
            throw new SearchException("Failed to create index: " + indexName, e);
        }
    }

    @Override
    public boolean deleteIndex(String indexName) {
        try {
            if (!indexExists(indexName)) {
                log.warn("Index '{}' does not exist, skip delete", indexName);
                return false;
            }
            var response = client.indices().delete(d -> d.index(indexName));
            log.info("Index '{}' deleted, acknowledged: {}", indexName, response.acknowledged());
            return response.acknowledged();
        } catch (Exception e) {
            throw new SearchException("Failed to delete index: " + indexName, e);
        }
    }

    @Override
    public boolean indexExists(String indexName) {
        try {
            return client.indices().exists(e -> e.index(indexName)).value();
        } catch (Exception e) {
            throw new SearchException("Failed to check index existence: " + indexName, e);
        }
    }

    @Override
    public void recreateIndex(String indexName) {
        deleteIndex(indexName);
        createIndex(indexName);
    }

    @Override
    public void initAllIndices() {
        for (IndexDefinition definition : indexDefinitions) {
            String indexName = definition.getIndexName();
            if (!indexExists(indexName)) {
                log.info("Index '{}' not found, creating...", indexName);
                createIndex(indexName);
            } else {
                log.info("Index '{}' already exists, skipping", indexName);
            }
        }
    }

    @Override
    public Map<String, Object> getIndexInfo(String indexName) {
        try {
            IndicesResponse response = client.cat().indices(i -> i.index(indexName));
            Map<String, Object> info = new HashMap<>();
            if (!response.valueBody().isEmpty()) {
                var record = response.valueBody().get(0);
                info.put("index", record.index());
                info.put("health", record.health());
                info.put("status", record.status());
                info.put("docsCount", record.docsCount());
                info.put("storeSize", record.storeSize());
            }
            return info;
        } catch (Exception e) {
            throw new SearchException("Failed to get index info: " + indexName, e);
        }
    }

    private IndexDefinition findDefinition(String indexName) {
        return indexDefinitions.stream()
                .filter(d -> d.getIndexName().equals(indexName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown index: " + indexName));
    }

    private String loadResource(String path) {
        try {
            ClassPathResource resource = new ClassPathResource(path);
            try (InputStream is = resource.getInputStream()) {
                return StreamUtils.copyToString(is, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            throw new SearchException("Failed to load resource: " + path, e);
        }
    }
}
