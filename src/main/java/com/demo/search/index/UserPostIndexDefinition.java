package com.demo.search.index;

import org.springframework.stereotype.Component;

@Component
public class UserPostIndexDefinition implements IndexDefinition {

    public static final String INDEX_NAME = "user_posts";

    @Override
    public String getIndexName() {
        return INDEX_NAME;
    }

    @Override
    public String getMappingResource() {
        return "mappings/user-posts-mapping.json";
    }

    @Override
    public String getSettingsResource() {
        return "settings/index-settings.json";
    }
}
