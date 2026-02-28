package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.model.Category;
import com.hashedin.huSpark.model.ServiceEntity;
import com.hashedin.huSpark.repository.CategoryRepository;
import com.hashedin.huSpark.repository.ServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * Minimal admin APIs to manage categories and services.
 */
@RestController
@RequestMapping("/admin")
public class AdminCatalogController {

    private static final Logger log = LoggerFactory.getLogger(AdminCatalogController.class);

    private final CategoryRepository categoryRepository;
    private final ServiceRepository serviceRepository;

    public AdminCatalogController(CategoryRepository categoryRepository, ServiceRepository serviceRepository) {
        this.categoryRepository = categoryRepository;
        this.serviceRepository = serviceRepository;
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Category> createCategory(@Valid @RequestBody Category c) {
        log.debug("POST /admin/categories {}", c.getName());
        Category saved = categoryRepository.save(c);
        return ResponseEntity.status(201).body(saved);
    }

    @PostMapping("/services")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ServiceEntity> createService(@Valid @RequestBody ServiceEntity s) {
        log.debug("POST /admin/services {}", s.getTitle());
        ServiceEntity saved = serviceRepository.save(s);
        return ResponseEntity.status(201).body(saved);
    }
}
