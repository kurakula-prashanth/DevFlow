
package com.devflow.backend.repository;

import com.devflow.backend.entity.Finding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FindingRepository extends JpaRepository<Finding, Long> {

    List<Finding> findAllByReview_Id(Long reviewId);

    List<Finding> findAllBySeverity(String severity);

    long countByReview_Id(Long reviewId);
}
