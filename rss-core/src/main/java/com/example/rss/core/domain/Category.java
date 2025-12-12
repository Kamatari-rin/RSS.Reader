package com.example.rss.core.domain;

import java.util.Objects;

public record Category(
        String id,
        String name
) {
    public Category {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("Category id must not be blank");
        }
        if (name.isBlank()) {
            throw new IllegalArgumentException("Category name must not be blank");
        }
    }
}
