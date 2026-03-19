package com.demo.search.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.search.Highlight;
import com.demo.search.common.SearchRequest;
import com.demo.search.common.SearchResponse;
import com.demo.search.common.SearchResponse.SearchHitItem;
import com.demo.search.exception.SearchException;
import com.demo.search.index.ArticleIndexDefinition;
import com.demo.search.index.ProductIndexDefinition;
import com.demo.search.index.UserPostIndexDefinition;
import com.demo.search.query.HighlightBuilder;
import com.demo.search.query.QueryBuilder;
import com.demo.search.query.SortBuilder;
import com.demo.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final ElasticsearchClient client;

    @Override
    public SearchResponse<Map<String, Object>> search(SearchRequest request) {
        List<String> indices = resolveIndices(request.getIndexTypes());
        return executeSearch(indices, request);
    }

    @Override
    public SearchResponse<Map<String, Object>> searchArticles(SearchRequest request) {
        request.setIndexTypes(List.of("articles"));
        return executeSearch(List.of(ArticleIndexDefinition.INDEX_NAME), request);
    }

    @Override
    public SearchResponse<Map<String, Object>> searchProducts(SearchRequest request) {
        request.setIndexTypes(List.of("products"));
        return executeSearch(List.of(ProductIndexDefinition.INDEX_NAME), request);
    }

    @Override
    public SearchResponse<Map<String, Object>> searchUserPosts(SearchRequest request) {
        request.setIndexTypes(List.of("user_posts"));
        return executeSearch(List.of(UserPostIndexDefinition.INDEX_NAME), request);
    }

    @SuppressWarnings("unchecked")
    private SearchResponse<Map<String, Object>> executeSearch(List<String> indices, SearchRequest request) {
        try {
            Query query = QueryBuilder.buildSearchQuery(request);
            Highlight highlight = HighlightBuilder.build();
            var sortOptions = SortBuilder.build(request);

            log.debug("Searching indices: {}, keyword: '{}', from: {}, size: {}",
                    indices, request.getKeyword(), request.getFrom(), request.getSize());

            var esResponse = client.search(s -> s
                            .index(indices)
                            .query(query)
                            .highlight(highlight)
                            .sort(sortOptions)
                            .from(request.getFrom())
                            .size(request.getSize())
                            .source(src -> src.filter(f -> f
                                    .excludes("suggest")
                            )),
                    Object.class
            );

            long total = esResponse.hits().total() != null ? esResponse.hits().total().value() : 0;
            long took = esResponse.took();

            List<SearchHitItem<Map<String, Object>>> hits = esResponse.hits().hits().stream()
                    .map(hit -> {
                        Map<String, Object> source = hit.source() instanceof Map
                                ? (Map<String, Object>) hit.source()
                                : new HashMap<>();

                        Map<String, List<String>> highlights = new HashMap<>();
                        if (hit.highlight() != null) {
                            hit.highlight().forEach(highlights::put);
                        }

                        return SearchHitItem.<Map<String, Object>>builder()
                                .id(hit.id())
                                .indexName(hit.index())
                                .score(hit.score() != null ? hit.score().floatValue() : 0f)
                                .source(source)
                                .highlights(highlights.isEmpty() ? null : highlights)
                                .build();
                    })
                    .collect(Collectors.toList());

            log.debug("Search completed: {} hits in {}ms", total, took);

            return SearchResponse.<Map<String, Object>>builder()
                    .total(total)
                    .took(took)
                    .page(request.getPage())
                    .size(request.getSize())
                    .hits(hits)
                    .build();

        } catch (Exception e) {
            throw new SearchException("Search failed", e);
        }
    }

    private List<String> resolveIndices(List<String> indexTypes) {
        if (indexTypes == null || indexTypes.isEmpty()) {
            return List.of(
                    ArticleIndexDefinition.INDEX_NAME,
                    ProductIndexDefinition.INDEX_NAME,
                    UserPostIndexDefinition.INDEX_NAME
            );
        }
        return indexTypes.stream()
                .map(type -> switch (type) {
                    case "articles" -> ArticleIndexDefinition.INDEX_NAME;
                    case "products" -> ProductIndexDefinition.INDEX_NAME;
                    case "user_posts" -> UserPostIndexDefinition.INDEX_NAME;
                    default -> type;
                })
                .collect(Collectors.toList());
    }
}
