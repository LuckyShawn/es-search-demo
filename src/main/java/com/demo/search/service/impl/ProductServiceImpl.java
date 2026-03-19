package com.demo.search.service.impl;

import com.demo.search.document.ProductDocument;
import com.demo.search.index.ProductIndexDefinition;
import com.demo.search.repository.ElasticsearchRepository;
import com.demo.search.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ElasticsearchRepository<ProductDocument> repository;

    private static final String INDEX = ProductIndexDefinition.INDEX_NAME;

    @Override
    public ProductDocument create(ProductDocument product) {
        if (product.getId() == null || product.getId().isBlank()) {
            product.setId(UUID.randomUUID().toString());
        }
        LocalDateTime now = LocalDateTime.now();
        product.setCreateTime(now);
        product.setUpdateTime(now);
        product.buildSuggest();
        repository.index(INDEX, product.getId(), product);
        return product;
    }

    @Override
    public ProductDocument update(String id, ProductDocument product) {
        product.setId(id);
        product.setUpdateTime(LocalDateTime.now());
        product.buildSuggest();
        repository.update(INDEX, id, product);
        return product;
    }

    @Override
    public void delete(String id) {
        repository.delete(INDEX, id);
    }

    @Override
    public Optional<ProductDocument> getById(String id) {
        return repository.getById(INDEX, id, ProductDocument.class);
    }

    @Override
    public int bulkImport(List<ProductDocument> products) {
        LocalDateTime now = LocalDateTime.now();
        products.forEach(p -> {
            if (p.getId() == null || p.getId().isBlank()) {
                p.setId(UUID.randomUUID().toString());
            }
            if (p.getCreateTime() == null) p.setCreateTime(now);
            if (p.getUpdateTime() == null) p.setUpdateTime(now);
            p.buildSuggest();
        });
        var response = repository.bulkIndex(INDEX, products, ProductDocument::getId);
        return products.size() - (int) response.items().stream().filter(i -> i.error() != null).count();
    }
}
