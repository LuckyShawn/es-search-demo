package com.demo.search.service;

import com.demo.search.document.UserPostDocument;
import java.util.List;
import java.util.Optional;

public interface UserPostService {

    UserPostDocument create(UserPostDocument post);

    UserPostDocument update(String id, UserPostDocument post);

    void delete(String id);

    Optional<UserPostDocument> getById(String id);

    int bulkImport(List<UserPostDocument> posts);
}
