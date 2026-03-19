package com.demo.search.controller;

import com.demo.search.common.ApiResponse;
import com.demo.search.common.SearchRequest;
import com.demo.search.common.SearchResponse;
import com.demo.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @PostMapping
    public ApiResponse<SearchResponse<Map<String, Object>>> search(@RequestBody SearchRequest request) {
        return ApiResponse.ok(searchService.search(request));
    }

    @PostMapping("/articles")
    public ApiResponse<SearchResponse<Map<String, Object>>> searchArticles(@RequestBody SearchRequest request) {
        return ApiResponse.ok(searchService.searchArticles(request));
    }

    @PostMapping("/products")
    public ApiResponse<SearchResponse<Map<String, Object>>> searchProducts(@RequestBody SearchRequest request) {
        return ApiResponse.ok(searchService.searchProducts(request));
    }

    @PostMapping("/user-posts")
    public ApiResponse<SearchResponse<Map<String, Object>>> searchUserPosts(@RequestBody SearchRequest request) {
        return ApiResponse.ok(searchService.searchUserPosts(request));
    }
}
