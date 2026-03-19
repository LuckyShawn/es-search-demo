package com.demo.search.service.impl;

import com.demo.search.document.ArticleDocument;
import com.demo.search.index.ArticleIndexDefinition;
import com.demo.search.repository.ElasticsearchRepository;
import com.demo.search.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ElasticsearchRepository<ArticleDocument> repository;

    private static final String INDEX = ArticleIndexDefinition.INDEX_NAME;

    @Override
    public ArticleDocument create(ArticleDocument article) {
        if (article.getId() == null || article.getId().isBlank()) {
            article.setId(UUID.randomUUID().toString());
        }
        LocalDateTime now = LocalDateTime.now();
        article.setCreateTime(now);
        article.setUpdateTime(now);
        article.buildSuggest();
        repository.index(INDEX, article.getId(), article);
        return article;
    }

    @Override
    public ArticleDocument update(String id, ArticleDocument article) {
        article.setId(id);
        article.setUpdateTime(LocalDateTime.now());
        article.buildSuggest();
        repository.update(INDEX, id, article);
        return article;
    }

    @Override
    public void delete(String id) {
        repository.delete(INDEX, id);
    }

    @Override
    public Optional<ArticleDocument> getById(String id) {
        return repository.getById(INDEX, id, ArticleDocument.class);
    }

    @Override
    public int bulkImport(List<ArticleDocument> articles) {
        LocalDateTime now = LocalDateTime.now();
        articles.forEach(a -> {
            if (a.getId() == null || a.getId().isBlank()) {
                a.setId(UUID.randomUUID().toString());
            }
            if (a.getCreateTime() == null) a.setCreateTime(now);
            if (a.getUpdateTime() == null) a.setUpdateTime(now);
            a.buildSuggest();
        });
        var response = repository.bulkIndex(INDEX, articles, ArticleDocument::getId);
        return articles.size() - (int) response.items().stream().filter(i -> i.error() != null).count();
    }
}
