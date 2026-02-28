package com.hashedin.huSpark.service;

import com.hashedin.huSpark.dto.ServiceDetailDto;
import com.hashedin.huSpark.dto.ServiceSummaryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Service that exposes catalog read operations and simple pricing.
 */
public interface CatalogService {
    Page<ServiceSummaryDto> listServices(String q, Pageable pageable, String sort);
    ServiceDetailDto getService(Long id);
    ServiceDetailDto seedSimpleService();
}
