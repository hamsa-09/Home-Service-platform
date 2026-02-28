package com.hashedin.huSpark.repository;

import com.hashedin.huSpark.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RatingRepository extends JpaRepository<Rating, Long> {
}
