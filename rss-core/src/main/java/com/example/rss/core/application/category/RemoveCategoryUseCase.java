package com.example.rss.core.application.category;

import com.example.rss.core.port.CategoryRepository;

import java.util.Objects;

public class RemoveCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public RemoveCategoryUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository, "categoryRepository must not be null");
    }

    public void remove(String categoryId) {
        categoryRepository.remove(categoryId);
    }
}
