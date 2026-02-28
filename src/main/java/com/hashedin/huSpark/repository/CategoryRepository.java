package com.hashedin.huSpark.repository;

import com.hashedin.huSpark.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
