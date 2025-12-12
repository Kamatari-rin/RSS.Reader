package com.example.rss.core.application.category;

import com.example.rss.core.domain.Category;

import java.util.List;
import java.util.Objects;

public class DefaultCategoryManagement implements CategoryManagement {

    private final AddCategoryUseCase addCategoryUseCase;
    private final RenameCategoryUseCase renameCategoryUseCase;
    private final RemoveCategoryAndUnassignFeedsUseCase removeCategoryUseCase;
    private final GetAllCategoriesUseCase getAllCategoriesUseCase;
    private final GetCategoryByIdUseCase getCategoryByIdUseCase;

    public DefaultCategoryManagement(GetCategoryByIdUseCase getCategoryByIdUseCase,
                                     AddCategoryUseCase addCategoryUseCase,
                                     RenameCategoryUseCase renameCategoryUseCase,
                                     RemoveCategoryAndUnassignFeedsUseCase removeCategoryUseCase,
                                     GetAllCategoriesUseCase getAllCategoriesUseCase) {
        this.getCategoryByIdUseCase = Objects.requireNonNull(getCategoryByIdUseCase, "categoryRepository must not be null");
        this.addCategoryUseCase = Objects.requireNonNull(addCategoryUseCase, "addCategoryUseCase must not be null");
        this.renameCategoryUseCase = Objects.requireNonNull(renameCategoryUseCase, "renameCategoryUseCase must not be null");
        this.removeCategoryUseCase = Objects.requireNonNull(removeCategoryUseCase, "removeCategoryUseCase must not be null");
        this.getAllCategoriesUseCase = Objects.requireNonNull(getAllCategoriesUseCase, "getAllCategoriesUseCase must not be null");
    }

    @Override
    public void add(String name) {
        addCategoryUseCase.add(name);
    }

    @Override
    public void rename(String id, String newName) {
        Objects.requireNonNull(id, "id must not be null");

        Category category = getCategoryByIdUseCase.get(id);
        renameCategoryUseCase.rename(category, newName);
    }

    @Override
    public void remove(String id) {
        removeCategoryUseCase.remove(id);
    }

    @Override
    public List<Category> getAll() {
        return getAllCategoriesUseCase.getAll();
    }
}
