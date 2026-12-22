
package com.eventsphere.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.eventsphere.entity.Category;
import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.repository.CategoryRepository;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> getAllCategories() {
        return repository.findAll();
    }

    public Category createCategory(Category category) {
        return repository.save(category);
    }
    public Category update(Long id, Category c) {
        Category existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        existing.setCategoryName(c.getCategoryName());
        existing.setDescription(c.getDescription());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
