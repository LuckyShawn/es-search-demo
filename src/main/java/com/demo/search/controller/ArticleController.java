package com.demo.search.controller;

import com.demo.search.common.ApiResponse;
import com.demo.search.document.ArticleDocument;
import com.demo.search.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @PostMapping
    public ApiResponse<ArticleDocument> create(@RequestBody ArticleDocument article) {
        return ApiResponse.ok(articleService.create(article));
    }

    @PutMapping("/{id}")
    public ApiResponse<ArticleDocument> update(@PathVariable String id, @RequestBody ArticleDocument article) {
        return ApiResponse.ok(articleService.update(id, article));
    }

    @GetMapping("/{id}")
    public ApiResponse<ArticleDocument> getById(@PathVariable String id) {
        return ApiResponse.ok(articleService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found: " + id)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        articleService.delete(id);
        return ApiResponse.ok("Article deleted: " + id);
    }

    @PostMapping("/bulk")
    public ApiResponse<Integer> bulkImport(@RequestBody List<ArticleDocument> articles) {
        return ApiResponse.ok("Imported", articleService.bulkImport(articles));
    }
}
