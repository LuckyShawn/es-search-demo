package com.demo.search.query;

import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.SortOrder;
import com.demo.search.common.SearchRequest;

import java.util.ArrayList;
import java.util.List;

public class SortBuilder {

    public static List<SortOptions> build(SearchRequest request) {
        List<SortOptions> sortOptions = new ArrayList<>();

        String sortField = request.getSort();
        SortOrder order = "asc".equalsIgnoreCase(request.getOrder()) ? SortOrder.Asc : SortOrder.Desc;

        if ("_score".equals(sortField)) {
            sortOptions.add(SortOptions.of(s -> s.score(sc -> sc.order(order))));
        } else {
            sortOptions.add(SortOptions.of(s -> s.field(f -> f.field(sortField).order(order))));
            // Secondary sort by score for tie-breaking
            sortOptions.add(SortOptions.of(s -> s.score(sc -> sc.order(SortOrder.Desc))));
        }

        return sortOptions;
    }
}
