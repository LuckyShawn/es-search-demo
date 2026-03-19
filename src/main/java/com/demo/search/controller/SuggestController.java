package com.demo.search.controller;

import com.demo.search.common.ApiResponse;
import com.demo.search.common.SuggestResponse;
import com.demo.search.service.SuggestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/suggest")
@RequiredArgsConstructor
public class SuggestController {

    private final SuggestService suggestService;

    @GetMapping
    public ApiResponse<SuggestResponse> suggest(
            @RequestParam String prefix,
            @RequestParam(required = false) List<String> types,
            @RequestParam(defaultValue = "5") int size) {
        return ApiResponse.ok(suggestService.suggest(prefix, types, size));
    }
}
