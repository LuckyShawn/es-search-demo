package com.demo.search.controller;

import com.demo.search.common.ApiResponse;
import com.demo.search.document.ProductDocument;
import com.demo.search.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ApiResponse<ProductDocument> create(@RequestBody ProductDocument product) {
        return ApiResponse.ok(productService.create(product));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductDocument> update(@PathVariable String id, @RequestBody ProductDocument product) {
        return ApiResponse.ok(productService.update(id, product));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDocument> getById(@PathVariable String id) {
        return ApiResponse.ok(productService.getById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found: " + id)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable String id) {
        productService.delete(id);
        return ApiResponse.ok("Product deleted: " + id);
    }

    @PostMapping("/bulk")
    public ApiResponse<Integer> bulkImport(@RequestBody List<ProductDocument> products) {
        return ApiResponse.ok("Imported", productService.bulkImport(products));
    }
}
