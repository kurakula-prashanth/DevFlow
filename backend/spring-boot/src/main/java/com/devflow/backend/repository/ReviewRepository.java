
package com.devflow.backend.repository;

import com.devflow.backend.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findAllByPullRequest_Id(Long pullRequestId);

    List<Review> findAllByStatus(String status);
}
