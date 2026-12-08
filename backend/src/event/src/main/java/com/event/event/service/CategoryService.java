package com.event.event.service;

import com.event.event.dto.CategoryResponse;
import com.event.event.entity.Category;
import com.event.event.repo.CategoryRepository;
import java.util.List;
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
        if (repository.existsByName(categoryName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        return CategoryResponse.from(repository.save(new Category(categoryName)));
    }
}
