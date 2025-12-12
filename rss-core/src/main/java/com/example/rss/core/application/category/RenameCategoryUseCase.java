package com.example.rss.core.application.category;

import com.example.rss.core.domain.Category;
import com.example.rss.core.port.CategoryRepository;

import java.util.List;
import java.util.Objects;

public class RenameCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public RenameCategoryUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = Objects.requireNonNull(categoryRepository);
    }

    public Category rename(Category category, String rawNewName) {
        Objects.requireNonNull(category, "category must not be null");

        String newName = normalizeName(rawNewName);
        if (newName == null) {
            throw new IllegalArgumentException("Category name must not be blank");
        }

        if (category.name().equals(newName)) {
            return category;
        }

        List<Category> all = categoryRepository.findAll();
        boolean exists = all.stream()
                .anyMatch(c -> !c.id().equals(category.id())
                        && c.name().equalsIgnoreCase(newName));
        if (exists) {
            throw new IllegalArgumentException("Category with this name already exists: " + newName);
        }

        Category updated = new Category(category.id(), newName);
        categoryRepository.save(updated);
        return updated;
    }

    private static String normalizeName(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
