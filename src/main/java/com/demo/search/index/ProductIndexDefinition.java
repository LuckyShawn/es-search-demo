package com.demo.search.index;

import org.springframework.stereotype.Component;

@Component
public class ProductIndexDefinition implements IndexDefinition {

    public static final String INDEX_NAME = "products";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public String getMappingResource() {
        return "mappings/products-mapping.json";
    }

    @Override
    public String getSettingsResource() {
        return "settings/index-settings.json";
    }
}
