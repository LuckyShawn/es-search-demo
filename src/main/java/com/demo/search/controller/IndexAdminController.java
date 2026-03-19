package com.demo.search.controller;

import com.demo.search.common.ApiResponse;
import com.demo.search.service.DataLoaderService;
import com.demo.search.service.IndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class IndexAdminController {

    private final IndexService indexService;
    private final DataLoaderService dataLoaderService;

    @PostMapping("/indices/init")
    public ApiResponse<String> initAllIndices() {
        indexService.initAllIndices();
        return ApiResponse.ok("All indices initialized");
    }

    @PostMapping("/indices/{indexName}/create")
    public ApiResponse<Boolean> createIndex(@PathVariable String indexName) {
        boolean result = indexService.createIndex(indexName);
        return ApiResponse.ok(result);
    }

    @DeleteMapping("/indices/{indexName}")
    public ApiResponse<Boolean> deleteIndex(@PathVariable String indexName) {
        boolean result = indexService.deleteIndex(indexName);
        return ApiResponse.ok(result);
    }

    @PostMapping("/indices/{indexName}/recreate")
    public ApiResponse<String> recreateIndex(@PathVariable String indexName) {
        indexService.recreateIndex(indexName);
        return ApiResponse.ok("Index '" + indexName + "' recreated");
    }

    @GetMapping("/indices/{indexName}/info")
    public ApiResponse<Map<String, Object>> getIndexInfo(@PathVariable String indexName) {
        return ApiResponse.ok(indexService.getIndexInfo(indexName));
    }

    @PostMapping("/data/load-samples")
    public ApiResponse<String> loadSampleData() {
        dataLoaderService.loadAllSampleData();
        return ApiResponse.ok("Sample data loaded");
    }
}
