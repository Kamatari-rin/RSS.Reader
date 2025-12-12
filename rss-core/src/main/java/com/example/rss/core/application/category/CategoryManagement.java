package com.example.rss.core.application.category;

import com.example.rss.core.domain.Category;
import java.util.List;

public interface CategoryManagement {

    void add(String name);

    void rename(String id, String newName);

    void remove(String id);

    List<Category> getAll();
}
