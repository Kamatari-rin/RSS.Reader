package com.example.rss.core.application.category;

import com.example.rss.core.domain.Category;
import com.example.rss.core.port.CategoryRepository;

import java.util.List;
import java.util.Objects;

public class GetAllCategoriesUseCase {

    private final CategoryRepository categoryRepository;

    public GetAllCategoriesUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository);
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }
}
