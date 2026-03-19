package com.demo.search.document;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDocument {

    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private String brand;
    private Map<String, String> specs;
    private List<String> tags;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updateTime;

    private Map<String, Object> suggest;

    public void buildSuggest() {
        List<String> inputs = new java.util.ArrayList<>();
        if (name != null) inputs.add(name);
        if (brand != null) inputs.add(brand);
        if (tags != null) inputs.addAll(tags);
        if (category != null) inputs.add(category);
        this.suggest = Map.of("input", inputs);
    }
}
