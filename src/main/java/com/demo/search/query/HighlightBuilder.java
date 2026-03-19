package com.demo.search.query;

import co.elastic.clients.elasticsearch.core.search.Highlight;
import co.elastic.clients.elasticsearch.core.search.HighlightField;

import java.util.HashMap;
import java.util.Map;

public class HighlightBuilder {

    public static Highlight build() {
        Map<String, HighlightField> fields = new HashMap<>();

        // Article fields
        fields.put("title", HighlightField.of(f -> f
                .numberOfFragments(1)
                .fragmentSize(200)
        ));
        fields.put("description", HighlightField.of(f -> f
                .numberOfFragments(2)
                .fragmentSize(150)
        ));
        fields.put("body", HighlightField.of(f -> f
                .numberOfFragments(3)
                .fragmentSize(150)
        ));

        // Product fields
        fields.put("name", HighlightField.of(f -> f
                .numberOfFragments(1)
                .fragmentSize(200)
        ));

        // User post fields
        fields.put("content", HighlightField.of(f -> f
                .numberOfFragments(3)
                .fragmentSize(150)
        ));

        return Highlight.of(h -> h
                .preTags("<em>")
                .postTags("</em>")
                .fields(fields)
        );
    }
}
