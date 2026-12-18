
package com.devflow.backend.repository;

import com.devflow.backend.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IssueRepository extends JpaRepository<Issue, Long> {

    Optional<Issue> findByGithubIssueId(Long githubIssueId);

    List<Issue> findAllByRepository_Id(Long repositoryId);

    boolean existsByGithubIssueId(Long githubIssueId);

    List<Issue> findAllByState(String state);
}
