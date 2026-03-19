package com.demo.search.service;

import com.demo.search.document.ProductDocument;
import java.util.List;
import java.util.Optional;

public interface ProductService {

    ProductDocument create(ProductDocument product);

    ProductDocument update(String id, ProductDocument product);

    void delete(String id);

    Optional<ProductDocument> getById(String id);

    int bulkImport(List<ProductDocument> products);
}
