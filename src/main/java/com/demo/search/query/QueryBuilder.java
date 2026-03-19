package com.demo.search.query;

import co.elastic.clients.elasticsearch._types.query_dsl.MultiMatchQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import com.demo.search.common.SearchRequest;

import java.util.ArrayList;
import java.util.List;

public class QueryBuilder {

    private static final List<String> ARTICLE_FIELDS = List.of(
            "title^3", "title.en^3",
            "description^2", "description.en^2",
            "body", "body.en",
            "tags^1.5"
    );

    private static final List<String> PRODUCT_FIELDS = List.of(
            "name^3", "name.en^3",
            "description^2", "description.en^2",
            "brand^1.5",
            "tags^1.5"
    );

    private static final List<String> USER_POST_FIELDS = List.of(
            "title^3", "title.en^3",
            "content^1.5", "content.en^1.5",
            "tags^1.5"
    );

    public static Query buildSearchQuery(SearchRequest request) {
        List<Query> mustQueries = new ArrayList<>();
        List<Query> filterQueries = new ArrayList<>();

        // Build multi_match query for keyword
        if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
            List<String> searchFields = getSearchFields(request.getIndexTypes());

            Query multiMatch = MultiMatchQuery.of(m -> m
                    .query(request.getKeyword())
                    .fields(searchFields)
                    .type(TextQueryType.BestFields)
                    .fuzziness("AUTO")
                    .minimumShouldMatch("75%")
                    .tieBreaker(0.3)
            )._toQuery();

            mustQueries.add(multiMatch);
        }

        // Build filters
        filterQueries.addAll(FilterBuilder.buildFilters(request));

        // Combine into bool query
        return Query.of(q -> q.bool(b -> {
            if (!mustQueries.isEmpty()) {
                b.must(mustQueries);
            } else {
                b.must(Query.of(mq -> mq.matchAll(ma -> ma)));
            }
            if (!filterQueries.isEmpty()) {
                b.filter(filterQueries);
            }
            return b;
        }));
    }

    private static List<String> getSearchFields(List<String> indexTypes) {
        if (indexTypes == null || indexTypes.isEmpty() || indexTypes.size() > 1) {
            // Cross-index search: include all fields
            List<String> allFields = new ArrayList<>();
            allFields.addAll(ARTICLE_FIELDS);
            // Add product-specific fields that differ
            allFields.add("name^3");
            allFields.add("name.en^3");
            allFields.add("brand^1.5");
            // Add user-post-specific fields
            allFields.add("content^1.5");
            allFields.add("content.en^1.5");
            return allFields.stream().distinct().toList();
        }

        String type = indexTypes.get(0);
        return switch (type) {
            case "articles" -> ARTICLE_FIELDS;
            case "products" -> PRODUCT_FIELDS;
            case "user_posts" -> USER_POST_FIELDS;
            default -> ARTICLE_FIELDS;
        };
    }
}
