package com.demo.search.index;

import org.springframework.stereotype.Component;

@Component
public class ArticleIndexDefinition implements IndexDefinition {

    public static final String INDEX_NAME = "articles";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public String getMappingResource() {
        return "mappings/articles-mapping.json";
    }

    @Override
    public String getSettingsResource() {
        return "settings/index-settings.json";
    }
}
