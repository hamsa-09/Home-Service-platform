package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.model.Category;
import com.hashedin.huSpark.model.ServiceEntity;
import com.hashedin.huSpark.repository.CategoryRepository;
import com.hashedin.huSpark.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class AdminCatalogControllerTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @InjectMocks
    private AdminCatalogController adminCatalogController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createCategory_returnsCreated() {
        Category c = new Category();
        c.setName("Cleaning");
        when(categoryRepository.save(c)).thenReturn(c);

        ResponseEntity<Category> resp = adminCatalogController.createCategory(c);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
    }

    @Test
    void createService_returnsCreated() {
        ServiceEntity s = new ServiceEntity();
        s.setTitle("Bathroom");
        when(serviceRepository.save(s)).thenReturn(s);

        ResponseEntity<ServiceEntity> resp = adminCatalogController.createService(s);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
    }
}
