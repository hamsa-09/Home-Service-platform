package com.hashedin.huSpark.repository;

import com.hashedin.huSpark.model.ExpertProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpertProfileRepository extends JpaRepository<ExpertProfile, Long> {
    ExpertProfile findByUserId(Long userId);
}
