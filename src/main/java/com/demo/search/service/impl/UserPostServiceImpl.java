package com.demo.search.service.impl;

import com.demo.search.document.UserPostDocument;
import com.demo.search.index.UserPostIndexDefinition;
import com.demo.search.repository.ElasticsearchRepository;
import com.demo.search.service.UserPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserPostServiceImpl implements UserPostService {

    private final ElasticsearchRepository<UserPostDocument> repository;

    private static final String INDEX = UserPostIndexDefinition.INDEX_NAME;

    @Override
    public UserPostDocument create(UserPostDocument post) {
        if (post.getId() == null || post.getId().isBlank()) {
            post.setId(UUID.randomUUID().toString());
        }
        LocalDateTime now = LocalDateTime.now();
        post.setCreateTime(now);
        post.setUpdateTime(now);
        if (post.getLikeCount() == null) post.setLikeCount(0);
        post.buildSuggest();
        repository.index(INDEX, post.getId(), post);
        return post;
    }

    @Override
    public UserPostDocument update(String id, UserPostDocument post) {
        post.setId(id);
        post.setUpdateTime(LocalDateTime.now());
        post.buildSuggest();
        repository.update(INDEX, id, post);
        return post;
    }

    @Override
    public void delete(String id) {
        repository.delete(INDEX, id);
    }

    @Override
    public Optional<UserPostDocument> getById(String id) {
        return repository.getById(INDEX, id, UserPostDocument.class);
    }

    @Override
    public int bulkImport(List<UserPostDocument> posts) {
        LocalDateTime now = LocalDateTime.now();
        posts.forEach(p -> {
            if (p.getId() == null || p.getId().isBlank()) {
                p.setId(UUID.randomUUID().toString());
            }
            if (p.getCreateTime() == null) p.setCreateTime(now);
            if (p.getUpdateTime() == null) p.setUpdateTime(now);
            if (p.getLikeCount() == null) p.setLikeCount(0);
            p.buildSuggest();
        });
        var response = repository.bulkIndex(INDEX, posts, UserPostDocument::getId);
        return posts.size() - (int) response.items().stream().filter(i -> i.error() != null).count();
    }
}
