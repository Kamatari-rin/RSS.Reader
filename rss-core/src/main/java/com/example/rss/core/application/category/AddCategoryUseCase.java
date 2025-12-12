package com.example.rss.core.application.category;

import com.example.rss.core.domain.Category;
import com.example.rss.core.port.CategoryRepository;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class AddCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public AddCategoryUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository);
    }

    public Category add(String rawName) {
        String name = normalizeName(rawName);
        if (name == null) {
            throw new IllegalArgumentException("Category name must not be blank");
        }

        List<Category> all = categoryRepository.findAll();
        boolean exists = all.stream()
                .anyMatch(c -> c.name().equalsIgnoreCase(name));
        if (exists) {
            throw new IllegalArgumentException("Category with this name already exists: " + name);
        }

        String id = UUID.randomUUID().toString();
        Category category = new Category(id, name);
        categoryRepository.save(category);
        return category;
    }

    private static String normalizeName(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
