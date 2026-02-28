package com.hashedin.huSpark.repository;

import com.hashedin.huSpark.model.ServiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRepository extends JpaRepository<ServiceEntity, Long> {
    Page<ServiceEntity> findByTitleContainingIgnoreCase(String q, Pageable pageable);
}
