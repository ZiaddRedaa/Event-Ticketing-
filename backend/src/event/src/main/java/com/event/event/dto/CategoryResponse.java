package com.event.event.dto;

import com.event.event.entity.Category;

public record CategoryResponse(long id, String name) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
