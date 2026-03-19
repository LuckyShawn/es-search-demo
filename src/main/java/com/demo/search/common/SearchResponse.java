package com.demo.search.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SearchResponse<T> {

    private long total;
    private long took;
    private int page;
    private int size;
    private List<SearchHitItem<T>> hits;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SearchHitItem<T> {
        private String id;
        private String indexName;
        private float score;
        private T source;
        private Map<String, List<String>> highlights;
    }
}
