package com.event.event.repo;

import com.event.event.entity.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findFirstByNameIgnoreCaseOrderByIdAsc(String name);

    List<Category> findAllByOrderByNameAsc();
}
