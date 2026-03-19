package com.demo.search.service;

import com.demo.search.document.ArticleDocument;
import java.util.List;
import java.util.Optional;

public interface ArticleService {

    ArticleDocument create(ArticleDocument article);

    ArticleDocument update(String id, ArticleDocument article);

    void delete(String id);

    Optional<ArticleDocument> getById(String id);

    int bulkImport(List<ArticleDocument> articles);
}
