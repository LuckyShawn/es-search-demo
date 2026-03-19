package com.demo.search.query;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.json.JsonData;
import com.demo.search.common.SearchRequest;

import java.util.ArrayList;
import java.util.List;

public class FilterBuilder {

    public static List<Query> buildFilters(SearchRequest request) {
        List<Query> filters = new ArrayList<>();

        // Category filter
        if (request.getCategory() != null && !request.getCategory().isBlank()) {
            filters.add(Query.of(q -> q.term(t -> t
                    .field("category")
                    .value(request.getCategory())
            )));
        }

        // Author filter
        if (request.getAuthor() != null && !request.getAuthor().isBlank()) {
            filters.add(Query.of(q -> q.term(t -> t
                    .field("author")
                    .value(request.getAuthor())
            )));
        }

        // Tags filter
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            filters.add(Query.of(q -> q.terms(t -> t
                    .field("tags")
                    .terms(tv -> tv.value(
                            request.getTags().stream()
                                    .map(co.elastic.clients.elasticsearch._types.FieldValue::of)
                                    .toList()
                    ))
            )));
        }

        // Date range filter (publishDate for articles, createTime for others)
        if (request.getDateFrom() != null || request.getDateTo() != null) {
            filters.add(buildDateRangeQuery("publishDate", request.getDateFrom(), request.getDateTo()));
        }

        // Price range filter (products only)
        if (request.getPriceMin() != null || request.getPriceMax() != null) {
            filters.add(Query.of(q -> q.range(r -> {
                r.field("price");
                if (request.getPriceMin() != null) {
                    r.gte(JsonData.of(request.getPriceMin()));
                }
                if (request.getPriceMax() != null) {
                    r.lte(JsonData.of(request.getPriceMax()));
                }
                return r;
            })));
        }

        return filters;
    }

    private static Query buildDateRangeQuery(String field, String from, String to) {
        return Query.of(q -> q.range(r -> {
            r.field(field);
            if (from != null && !from.isBlank()) {
                r.gte(JsonData.of(from));
            }
            if (to != null && !to.isBlank()) {
                r.lte(JsonData.of(to));
            }
            return r;
        }));
    }
}
