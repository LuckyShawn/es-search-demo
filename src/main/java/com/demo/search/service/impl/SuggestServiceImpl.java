package com.demo.search.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.CompletionSuggestOption;
import co.elastic.clients.elasticsearch.core.search.Suggestion;
import com.demo.search.common.SuggestResponse;
import com.demo.search.common.SuggestResponse.SuggestionItem;
import com.demo.search.exception.SearchException;
import com.demo.search.index.ArticleIndexDefinition;
import com.demo.search.index.ProductIndexDefinition;
import com.demo.search.index.UserPostIndexDefinition;
import com.demo.search.service.SuggestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SuggestServiceImpl implements SuggestService {

    private final ElasticsearchClient client;

    @Override
    public SuggestResponse suggest(String prefix, List<String> indexTypes, int size) {
        List<String> indices = resolveIndices(indexTypes);
        List<SuggestionItem> allSuggestions = new ArrayList<>();

        for (String index : indices) {
            try {
                List<SuggestionItem> items = suggestFromIndex(index, prefix, size);
                allSuggestions.addAll(items);
            } catch (Exception e) {
                log.warn("Suggest failed for index '{}': {}", index, e.getMessage());
            }
        }

        // Deduplicate by text, keep highest score
        Map<String, SuggestionItem> deduped = new LinkedHashMap<>();
        allSuggestions.stream()
                .sorted(Comparator.comparingDouble(SuggestionItem::getScore).reversed())
                .forEach(item -> deduped.putIfAbsent(item.getText().toLowerCase(), item));

        List<SuggestionItem> result = deduped.values().stream()
                .limit(size)
                .collect(Collectors.toList());

        return SuggestResponse.builder().suggestions(result).build();
    }

    private List<SuggestionItem> suggestFromIndex(String index, String prefix, int size) throws Exception {
        SearchResponse<Object> response = client.search(s -> s
                        .index(index)
                        .size(0)
                        .suggest(sg -> sg
                                .suggesters("autocomplete", fs -> fs
                                        .prefix(prefix)
                                        .completion(c -> c
                                                .field("suggest")
                                                .size(size)
                                                .skipDuplicates(true)
                                                .fuzzy(f -> f
                                                        .fuzziness("AUTO")
                                                        .prefixLength(2)
                                                )
                                        )
                                )
                        ),
                Object.class
        );

        List<SuggestionItem> items = new ArrayList<>();
        if (response.suggest() != null && response.suggest().containsKey("autocomplete")) {
            List<Suggestion<Object>> suggestions = response.suggest().get("autocomplete");
            for (Suggestion<Object> suggestion : suggestions) {
                if (suggestion.isCompletion()) {
                    for (CompletionSuggestOption<Object> option : suggestion.completion().options()) {
                        items.add(SuggestionItem.builder()
                                .text(option.text())
                                .score(option.score() != null ? option.score() : 0)
                                .indexType(indexToType(index))
                                .build());
                    }
                }
            }
        }

        return items;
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

    private String indexToType(String index) {
        return switch (index) {
            case "articles" -> "articles";
            case "products" -> "products";
            case "user_posts" -> "user_posts";
            default -> index;
        };
    }
}
