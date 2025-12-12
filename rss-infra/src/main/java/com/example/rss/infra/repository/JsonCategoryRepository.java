package com.example.rss.infra.repository;

import com.example.rss.core.domain.Category;
import com.example.rss.core.port.CategoryRepository;
import com.example.rss.infra.json.ObjectMapperFactory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JsonCategoryRepository implements CategoryRepository {

    private final Path file;
    private final ObjectMapper mapper;

    private record StoredCategory(String id, String name) {}

    public JsonCategoryRepository(Path file) {
        this.file = file;
        this.mapper = ObjectMapperFactory.get();
    }

    @Override
    public List<Category> findAll() {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<StoredCategory> stored = mapper.readValue(
                    file.toFile(),
                    new TypeReference<List<StoredCategory>>() {}
            );
            List<Category> result = new ArrayList<>();
            for (StoredCategory s : stored) {
                result.add(new Category(
                        s.id(),
                        s.name()
                ));
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException("Failed to read categories file: " + file, e);
        }
    }

    @Override
    public void save(Category category) {
        List<Category> all = new ArrayList<>(findAll());
        all.removeIf(c -> c.id().equals(category.id()));
        all.add(category);
        writeAll(all);
    }

    @Override
    public void remove(String categoryId) {
        List<Category> all = new ArrayList<>(findAll());
        all.removeIf(c -> c.id().equals(categoryId));
        writeAll(all);
    }

    @Override
    public Optional<Category> findById(String id) {
        return findAll().stream()
                .filter(c -> c.id().equals(id))
                .findFirst();
    }

    private void writeAll(List<Category> categories) {
        try {
            List<StoredCategory> stored = new ArrayList<>();
            for (Category c : categories) {
                stored.add(new StoredCategory(
                        c.id(),
                        c.name()
                ));
            }
            Files.createDirectories(file.getParent());
            mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), stored);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write categories file: " + file, e);
        }
    }
}
