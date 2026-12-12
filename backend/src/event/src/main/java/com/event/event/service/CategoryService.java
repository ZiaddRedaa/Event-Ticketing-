package com.event.event.service;

import com.event.event.dto.CategoryResponse;
import com.event.event.entity.Category;
import com.event.event.repo.CategoryRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CategoryService {
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<CategoryResponse> list() {
        return repository.findAllByOrderByNameAsc().stream()
            .map(CategoryResponse::from)
            .toList();
    }

    public synchronized CategoryResponse create(String name) {
        String categoryName = name.strip();
        if (repository.findFirstByNameIgnoreCaseOrderByIdAsc(categoryName).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        return CategoryResponse.from(repository.save(new Category(categoryName)));
    }

    public Category resolve(Long categoryId, String name) {
        if (categoryId != null && (name == null || name.isBlank())) {
            return repository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        }
        if (categoryId == null && name != null && !name.isBlank()) {
            return findOrCreate(name.strip());
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a category ID or a category name");
    }

    private synchronized Category findOrCreate(String name) {
        return repository.findFirstByNameIgnoreCaseOrderByIdAsc(name).orElseGet(() -> {
            try {
                return repository.saveAndFlush(new Category(name));
            } catch (DataIntegrityViolationException failure) {
                // Another request may have inserted the name after the lookup.
                return repository.findFirstByNameIgnoreCaseOrderByIdAsc(name).orElseThrow(() -> failure);
            }
        });
    }
}
