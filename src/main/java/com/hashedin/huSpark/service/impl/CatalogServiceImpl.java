package com.hashedin.huSpark.service.impl;

import com.hashedin.huSpark.dto.AddonDto;
import com.hashedin.huSpark.dto.ServiceDetailDto;
import com.hashedin.huSpark.dto.ServiceSummaryDto;
import com.hashedin.huSpark.model.Addon;
import com.hashedin.huSpark.model.Category;
import com.hashedin.huSpark.model.ServiceEntity;
import com.hashedin.huSpark.repository.CategoryRepository;
import com.hashedin.huSpark.repository.ServiceRepository;
import com.hashedin.huSpark.service.CatalogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CatalogServiceImpl implements CatalogService {

    private static final Logger log = LoggerFactory.getLogger(CatalogServiceImpl.class);

    private final ServiceRepository serviceRepository;
    private final CategoryRepository categoryRepository;

    public CatalogServiceImpl(ServiceRepository serviceRepository, CategoryRepository categoryRepository) {
        this.serviceRepository = serviceRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public Page<ServiceSummaryDto> listServices(String q, Pageable pageable, String sort) {
        log.debug("Listing services q={} page={} sort={}", q, pageable, sort);
        // Resolve named sort options (priceAsc | priceDesc). If none provided, respect pageable.getSort().
        Sort sortObj = Sort.unsorted();
        if ("priceAsc".equalsIgnoreCase(sort)) {
            sortObj = Sort.by(Sort.Direction.ASC, "basePrice");
        } else if ("priceDesc".equalsIgnoreCase(sort)) {
            sortObj = Sort.by(Sort.Direction.DESC, "basePrice");
        } else if (pageable.getSort().isSorted()) {
            sortObj = pageable.getSort();
        }

        Pageable resolved = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sortObj);

        Page<ServiceEntity> page;
        if (q != null && !q.isBlank()) {
            page = serviceRepository.findByTitleContainingIgnoreCase(q, resolved);
        } else {
            page = serviceRepository.findAll(resolved);
        }

        List<ServiceSummaryDto> items = page.getContent().stream().map(s -> {
            ServiceSummaryDto dto = new ServiceSummaryDto();
            dto.setId(s.getId());
            dto.setTitle(s.getTitle());
            dto.setCategory(s.getCategory() != null ? s.getCategory().getName() : null);
            dto.setBasePrice(s.getBasePrice());
            return dto;
        }).collect(Collectors.toList());

        // return results with the resolved pageable so metadata (including sort) reflects the actual query
        return new PageImpl<>(items, resolved, page.getTotalElements());
    }

    @Override
    public ServiceDetailDto getService(Long id) {
        log.debug("Get service detail id={}", id);
        ServiceEntity s = serviceRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Service not found"));
        ServiceDetailDto dto = new ServiceDetailDto();
        dto.setId(s.getId());
        dto.setTitle(s.getTitle());
        dto.setCategory(s.getCategory() != null ? s.getCategory().getName() : null);
        dto.setBasePrice(s.getBasePrice());
        dto.setDescription(s.getDescription());
        dto.setAddons(s.getAddons() != null ? s.getAddons().stream().map(a -> {
            AddonDto ad = new AddonDto();
            ad.setId(a.getId());
            ad.setTitle(a.getTitle());
            ad.setPrice(a.getPrice());
            return ad;
        }).collect(Collectors.toList()) : List.of());
        return dto;
    }

    @Override
    public ServiceDetailDto seedSimpleService() {
        Category cat = new Category();
        cat.setName("Cleaning");
        cat.setDescription("Home cleaning services");
        categoryRepository.save(cat);

        ServiceEntity s = new ServiceEntity();
        s.setTitle("Bathroom Cleaning");
        s.setCategory(cat);
        s.setBasePrice(new BigDecimal("250"));
        s.setDescription("Cleaning of bathroom and fixtures");

        Addon extra = new Addon();
        extra.setTitle("Extra Scrub");
        extra.setPrice(new BigDecimal("50"));
        s.setAddons(List.of(extra));

        serviceRepository.save(s);
        return getService(s.getId());
    }
}
