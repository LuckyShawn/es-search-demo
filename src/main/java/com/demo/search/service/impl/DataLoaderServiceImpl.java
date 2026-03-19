package com.demo.search.service.impl;

import com.demo.search.document.ArticleDocument;
import com.demo.search.document.ProductDocument;
import com.demo.search.document.UserPostDocument;
import com.demo.search.service.ArticleService;
import com.demo.search.service.DataLoaderService;
import com.demo.search.service.ProductService;
import com.demo.search.service.UserPostService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataLoaderServiceImpl implements DataLoaderService {

    private final ArticleService articleService;
    private final ProductService productService;
    private final UserPostService userPostService;
    private final ObjectMapper objectMapper;

    @Override
    public int loadSampleArticles() {
        try {
            List<ArticleDocument> articles = loadJson("data/sample-articles.json",
                    new TypeReference<>() {});
            int count = articleService.bulkImport(articles);
            log.info("Loaded {} sample articles", count);
            return count;
        } catch (Exception e) {
            log.error("Failed to load sample articles", e);
            return 0;
        }
    }

    @Override
    public int loadSampleProducts() {
        try {
            List<ProductDocument> products = loadJson("data/sample-products.json",
                    new TypeReference<>() {});
            int count = productService.bulkImport(products);
            log.info("Loaded {} sample products", count);
            return count;
        } catch (Exception e) {
            log.error("Failed to load sample products", e);
            return 0;
        }
    }

    @Override
    public int loadSampleUserPosts() {
        try {
            List<UserPostDocument> posts = loadJson("data/sample-user-posts.json",
                    new TypeReference<>() {});
            int count = userPostService.bulkImport(posts);
            log.info("Loaded {} sample user posts", count);
            return count;
        } catch (Exception e) {
            log.error("Failed to load sample user posts", e);
            return 0;
        }
    }

    @Override
    public void loadAllSampleData() {
        loadSampleArticles();
        loadSampleProducts();
        loadSampleUserPosts();
        log.info("All sample data loaded");
    }

    private <T> T loadJson(String path, TypeReference<T> typeRef) throws Exception {
        ClassPathResource resource = new ClassPathResource(path);
        try (InputStream is = resource.getInputStream()) {
            return objectMapper.readValue(is, typeRef);
        }
    }
}
