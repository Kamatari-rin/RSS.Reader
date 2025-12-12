package com.example.rss.core.application.category;

import com.example.rss.core.domain.Category;
import com.example.rss.core.port.CategoryRepository;

import static java.util.Objects.requireNonNull;

public class GetCategoryByIdUseCase {
    private final CategoryRepository repo;
    public GetCategoryByIdUseCase(CategoryRepository repo) { this.repo = requireNonNull(repo); }

    public Category get(String id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Category not found: " + id));
    }
}
