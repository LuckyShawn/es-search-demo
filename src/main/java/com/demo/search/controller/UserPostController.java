package com.demo.search.controller;

import com.demo.search.common.ApiResponse;
import com.demo.search.document.UserPostDocument;
import com.demo.search.service.UserPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user-posts")
@RequiredArgsConstructor
public class UserPostController {

    private final UserPostService userPostService;

    @PostMapping
    public ApiResponse<UserPostDocument> create(@RequestBody UserPostDocument post) {
        return ApiResponse.ok(userPostService.create(post));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserPostDocument> update(@PathVariable String id, @RequestBody UserPostDocument post) {
        return ApiResponse.ok(userPostService.update(id, post));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserPostDocument> getById(@PathVariable String id) {
        return ApiResponse.ok(userPostService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found: " + id)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        userPostService.delete(id);
        return ApiResponse.ok("Post deleted: " + id);
    }

    @PostMapping("/bulk")
    public ApiResponse<Integer> bulkImport(@RequestBody List<UserPostDocument> posts) {
        return ApiResponse.ok("Imported", userPostService.bulkImport(posts));
    }
}
