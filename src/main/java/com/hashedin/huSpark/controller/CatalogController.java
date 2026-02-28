package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.ServiceDetailDto;
import com.hashedin.huSpark.dto.ServiceSummaryDto;
import com.hashedin.huSpark.service.CatalogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public APIs for browsing services and getting quotes.
 */
@RestController
@RequestMapping("/services")
public class CatalogController {

    private static final Logger log = LoggerFactory.getLogger(CatalogController.class);

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public ResponseEntity<Page<ServiceSummaryDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String sort
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ServiceSummaryDto> result = catalogService.listServices(q, pageable, sort);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{serviceId}")
    public ResponseEntity<ServiceDetailDto> get(@PathVariable Long serviceId) {
        ServiceDetailDto dto = catalogService.getService(serviceId);
        return ResponseEntity.ok(dto);
    }
}
