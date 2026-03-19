package com.demo.search.document;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPostDocument {

    private String id;
    private String title;
    private String content;
    private String author;
    private List<String> tags;
    private Integer likeCount;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime updateTime;

    private Map<String, Object> suggest;

    public void buildSuggest() {
        List<String> inputs = new java.util.ArrayList<>();
        if (title != null) inputs.add(title);
        if (tags != null) inputs.addAll(tags);
        this.suggest = Map.of("input", inputs);
    }
}
