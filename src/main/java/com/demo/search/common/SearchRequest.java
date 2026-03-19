package com.demo.search.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SearchRequest {

    private String keyword;

    @Builder.Default
    private List<String> indexTypes = List.of("articles", "products", "user_posts");

    // Filters
    private String category;
    private String author;
    private List<String> tags;
    private String dateFrom;
    private String dateTo;
    private BigDecimal priceMin;
    private BigDecimal priceMax;

    // Pagination
    @Builder.Default
    private int page = 0;

    @Builder.Default
    private int size = 10;

    // Sorting
    @Builder.Default
    private String sort = "_score";

    @Builder.Default
    private String order = "desc";

    public int getSize() {
        return Math.min(Math.max(size, 1), 100);
    }

    public int getFrom() {
        return page * getSize();
    }
}
