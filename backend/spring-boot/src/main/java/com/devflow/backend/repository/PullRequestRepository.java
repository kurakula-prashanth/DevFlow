package com.devflow.backend.repository;

import com.devflow.backend.entity.PullRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PullRequestRepository
        extends JpaRepository<PullRequest, Long> {

    Optional<PullRequest> findByGithubPrId(Long githubPrId);

    List<PullRequest> findAllByRepository_Id(Long repositoryId);

    boolean existsByGithubPrId(Long githubPrId);
}
