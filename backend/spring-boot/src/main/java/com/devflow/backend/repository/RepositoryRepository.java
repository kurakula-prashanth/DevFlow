
package com.devflow.backend.repository;

import com.devflow.backend.entity.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepositoryRepository
        extends JpaRepository<Repository, Long> {

    // Find a repository using its GitHub repository ID
    Optional<Repository> findByGithubRepoId(Long githubRepoId);

    // Find all repositories connected by a particular user
    List<Repository> findAllByUser_Id(Long userId);

    // Check whether a GitHub repository is already registered
    boolean existsByGithubRepoId(Long githubRepoId);
}
