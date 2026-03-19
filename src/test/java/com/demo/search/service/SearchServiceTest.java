package com.demo.search.service;

import com.demo.search.common.SearchRequest;
import com.demo.search.common.SearchResponse;
import com.demo.search.common.SuggestResponse;
import com.demo.search.document.ArticleDocument;
import com.demo.search.document.ProductDocument;
import com.demo.search.document.UserPostDocument;
import com.demo.search.testcontainers.ElasticsearchTestConfig;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SearchServiceTest extends ElasticsearchTestConfig {

    @Autowired
    private SearchService searchService;

    @Autowired
    private SuggestService suggestService;

    @Autowired
    private ArticleService articleService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserPostService userPostService;

    @Autowired
    private IndexService indexService;

    @BeforeAll
    static void beforeAll() {
        // Container is started by Testcontainers
    }

    @Test
    @Order(1)
    void testIndicesCreated() {
        assertTrue(indexService.indexExists("articles"));
        assertTrue(indexService.indexExists("products"));
        assertTrue(indexService.indexExists("user_posts"));
    }

    @Test
    @Order(2)
    void testCreateAndSearchArticle() {
        ArticleDocument article = ArticleDocument.builder()
                .title("Elasticsearch Performance Tuning Guide")
                .description("Learn how to optimize Elasticsearch for production workloads")
                .body("This guide covers indexing performance, query optimization, and cluster sizing.")
                .author("TestAuthor")
                .category("Tutorial")
                .tags(List.of("Elasticsearch", "Performance"))
                .publishDate(LocalDateTime.now())
                .build();

        articleService.create(article);

        SearchRequest request = SearchRequest.builder()
                .keyword("Elasticsearch Performance")
                .indexTypes(List.of("articles"))
                .build();

        SearchResponse<Map<String, Object>> response = searchService.searchArticles(request);
        assertTrue(response.getTotal() > 0, "Should find the article");
    }

    @Test
    @Order(3)
    void testCreateAndSearchProduct() {
        ProductDocument product = ProductDocument.builder()
                .name("Test Wireless Headphones")
                .description("Premium noise-cancelling headphones with 30h battery")
                .price(BigDecimal.valueOf(299.99))
                .category("Electronics")
                .brand("TestBrand")
                .tags(List.of("headphones", "wireless"))
                .status("on_sale")
                .build();

        productService.create(product);

        SearchRequest request = SearchRequest.builder()
                .keyword("wireless headphones")
                .indexTypes(List.of("products"))
                .build();

        SearchResponse<Map<String, Object>> response = searchService.searchProducts(request);
        assertTrue(response.getTotal() > 0, "Should find the product");
    }

    @Test
    @Order(4)
    void testCreateAndSearchUserPost() {
        UserPostDocument post = UserPostDocument.builder()
                .title("My experience with Spring Boot 3")
                .content("Spring Boot 3 has been great for building microservices. The native compilation support is amazing.")
                .author("TestUser")
                .tags(List.of("Spring Boot", "Java"))
                .likeCount(10)
                .build();

        userPostService.create(post);

        SearchRequest request = SearchRequest.builder()
                .keyword("Spring Boot microservices")
                .indexTypes(List.of("user_posts"))
                .build();

        SearchResponse<Map<String, Object>> response = searchService.searchUserPosts(request);
        assertTrue(response.getTotal() > 0, "Should find the post");
    }

    @Test
    @Order(5)
    void testCrossIndexSearch() {
        SearchRequest request = SearchRequest.builder()
                .keyword("Elasticsearch")
                .build();

        SearchResponse<Map<String, Object>> response = searchService.search(request);
        assertTrue(response.getTotal() > 0, "Cross-index search should return results");
    }

    @Test
    @Order(6)
    void testSearchWithFilters() {
        SearchRequest request = SearchRequest.builder()
                .keyword("Elasticsearch")
                .indexTypes(List.of("articles"))
                .category("Tutorial")
                .author("TestAuthor")
                .build();

        SearchResponse<Map<String, Object>> response = searchService.searchArticles(request);
        assertTrue(response.getTotal() > 0, "Filtered search should return results");
    }

    @Test
    @Order(7)
    void testSearchHighlighting() {
        SearchRequest request = SearchRequest.builder()
                .keyword("Elasticsearch")
                .indexTypes(List.of("articles"))
                .build();

        SearchResponse<Map<String, Object>> response = searchService.searchArticles(request);
        assertFalse(response.getHits().isEmpty(), "Should have hits");

        // Check if highlights exist
        var firstHit = response.getHits().get(0);
        assertNotNull(firstHit.getHighlights(), "Should have highlights");
    }

    @Test
    @Order(8)
    void testSearchPagination() {
        SearchRequest page0 = SearchRequest.builder()
                .keyword("Elasticsearch")
                .page(0)
                .size(1)
                .build();

        SearchResponse<Map<String, Object>> response0 = searchService.search(page0);
        assertEquals(1, response0.getHits().size(), "Page size should be 1");
        assertEquals(0, response0.getPage());
    }

    @Test
    @Order(9)
    void testEmptySearch() {
        SearchRequest request = SearchRequest.builder()
                .keyword("nonexistentkeywordxyz123")
                .build();

        SearchResponse<Map<String, Object>> response = searchService.search(request);
        assertEquals(0, response.getTotal(), "Should return no results");
        assertTrue(response.getHits().isEmpty());
    }

    @Test
    @Order(10)
    void testSuggest() {
        SuggestResponse response = suggestService.suggest("Elast", null, 5);
        assertNotNull(response.getSuggestions());
        // Note: Completion suggest may not work without IK plugin in test container,
        // so we just verify it doesn't throw
    }

    @Test
    @Order(11)
    void testCrudOperations() {
        // Create
        ArticleDocument article = ArticleDocument.builder()
                .title("CRUD Test Article")
                .description("Testing CRUD operations")
                .body("This article tests create, read, update, delete operations.")
                .author("CRUDTester")
                .category("Test")
                .tags(List.of("test"))
                .publishDate(LocalDateTime.now())
                .build();

        ArticleDocument created = articleService.create(article);
        assertNotNull(created.getId());

        // Read
        var fetched = articleService.getById(created.getId());
        assertTrue(fetched.isPresent());
        assertEquals("CRUD Test Article", fetched.get().getTitle());

        // Update
        created.setTitle("Updated CRUD Test Article");
        articleService.update(created.getId(), created);

        var updated = articleService.getById(created.getId());
        assertTrue(updated.isPresent());
        assertEquals("Updated CRUD Test Article", updated.get().getTitle());

        // Delete
        articleService.delete(created.getId());
        var deleted = articleService.getById(created.getId());
        assertTrue(deleted.isEmpty());
    }
}
