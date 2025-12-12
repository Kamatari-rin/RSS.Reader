package com.example.rss.core.port;

import com.example.rss.core.domain.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    List<Category> findAll();

    void save(Category category);

    void remove(String categoryId);

    Optional<Category> findById(String id);
}
