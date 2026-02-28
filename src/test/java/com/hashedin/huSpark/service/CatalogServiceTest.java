package com.hashedin.huSpark.service;

import com.hashedin.huSpark.dto.ServiceSummaryDto;
import com.hashedin.huSpark.model.Category;
import com.hashedin.huSpark.model.ServiceEntity;
import com.hashedin.huSpark.repository.ServiceRepository;
import com.hashedin.huSpark.service.impl.CatalogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatalogServiceTest {

    private ServiceRepository serviceRepository;
    private com.hashedin.huSpark.repository.CategoryRepository categoryRepository;
    private CatalogService catalogService;

    @BeforeEach
    void setup() {
        serviceRepository = mock(ServiceRepository.class);
        categoryRepository = mock(com.hashedin.huSpark.repository.CategoryRepository.class);
        catalogService = new CatalogServiceImpl(serviceRepository, categoryRepository);
    }

    @Test
    void listServices_returnsSummaries() {
        ServiceEntity s = new ServiceEntity();
        s.setId(1L);
        s.setTitle("Bathroom Cleaning");
        Category c = new Category();
        c.setName("Cleaning");
        s.setCategory(c);
        s.setBasePrice(new BigDecimal("250"));

        when(serviceRepository.findAll(PageRequest.of(0, 10))).thenReturn(new PageImpl<>(List.of(s)));

        var page = catalogService.listServices(null, PageRequest.of(0,10), null);
        assertEquals(1, page.getTotalElements());
        ServiceSummaryDto dto = page.getContent().get(0);
        assertEquals("Bathroom Cleaning", dto.getTitle());
        assertEquals("Cleaning", dto.getCategory());
    }

    @Test
    void listServices_sortByPriceAsc_usesRepositorySortedPage() {
        ServiceEntity s1 = new ServiceEntity(); s1.setId(1L); s1.setTitle("S1"); s1.setBasePrice(new BigDecimal("100"));
        ServiceEntity s2 = new ServiceEntity(); s2.setId(2L); s2.setTitle("S2"); s2.setBasePrice(new BigDecimal("200"));

        when(serviceRepository.findAll(PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "basePrice"))))
                .thenReturn(new PageImpl<>(List.of(s1, s2)));

        var page = catalogService.listServices(null, PageRequest.of(0,10), "priceAsc");
        assertEquals(2, page.getTotalElements());
        assertEquals(new BigDecimal("100"), page.getContent().get(0).getBasePrice());
    }
}
