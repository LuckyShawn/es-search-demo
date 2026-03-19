package com.demo.search.index;

public interface IndexDefinition {

    String getIndexName();

    String getMappingResource();

    String getSettingsResource();
}
