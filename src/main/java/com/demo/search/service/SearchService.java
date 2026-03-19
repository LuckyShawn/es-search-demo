package com.demo.search.service;

import com.demo.search.common.SearchRequest;
import com.demo.search.common.SearchResponse;

import java.util.Map;

public interface SearchService {

    SearchResponse<Map<String, Object>> search(SearchRequest request);

    SearchResponse<Map<String, Object>> searchArticles(SearchRequest request);

    SearchResponse<Map<String, Object>> searchProducts(SearchRequest request);

    SearchResponse<Map<String, Object>> searchUserPosts(SearchRequest request);
}
