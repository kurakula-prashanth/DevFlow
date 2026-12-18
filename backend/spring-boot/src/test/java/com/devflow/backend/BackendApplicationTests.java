
package com.devflow.backend;

import com.devflow.backend.entity.User;
import com.devflow.backend.entity.Repository;
import com.devflow.backend.entity.PullRequest;
import com.devflow.backend.entity.Review;
import com.devflow.backend.entity.Finding;
import com.devflow.backend.entity.Issue;

import com.devflow.backend.repository.UserRepository;
import com.devflow.backend.repository.RepositoryRepository;
import com.devflow.backend.repository.PullRequestRepository;
import com.devflow.backend.repository.ReviewRepository;
import com.devflow.backend.repository.FindingRepository;
import com.devflow.backend.repository.IssueRepository;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BackendApplicationTests {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private RepositoryRepository repositoryRepository;

	@Autowired
	private PullRequestRepository pullRequestRepository;

	@Autowired
	private ReviewRepository reviewRepository;

	@Autowired
	private FindingRepository findingRepository;

	@Autowired
	private IssueRepository issueRepository;


	// TEST 1: USER

	@Test
	void shouldSaveAndRetrieveUser() {

		User user = new User(
				123456789L,
				"devflow_test",
				"devflow@example.com",
				"https://example.com/avatar.png"
		);

		User savedUser = userRepository.saveAndFlush(user);

		assertNotNull(savedUser.getId());

		User retrievedUser = userRepository
				.findById(savedUser.getId())
				.orElseThrow();

		assertEquals("devflow_test", retrievedUser.getUsername());
		assertEquals(123456789L, retrievedUser.getGithubUserId());
		assertEquals("devflow@example.com", retrievedUser.getEmail());

		assertNotNull(retrievedUser.getCreatedAt());
		assertNotNull(retrievedUser.getUpdatedAt());
	}


	// TEST 2: REPOSITORY

	@Test
	void shouldSaveRepositoryAndAssociateWithUser() {

		User user = new User(
				87654321L,
				"repository_test_user",
				"repository_test@example.com",
				"https://example.com/avatar.png"
		);

		User savedUser = userRepository.saveAndFlush(user);

		Repository repository = new Repository(
				987654321L,
				"DevFlow",
				"repository_test_user/DevFlow",
				"AI-powered code review platform",
				"https://github.com/repository_test_user/DevFlow",
				"main",
				false,
				savedUser
		);

		Repository savedRepository =
				repositoryRepository.saveAndFlush(repository);

		assertNotNull(savedRepository.getId());

		Repository retrievedRepository = repositoryRepository
				.findByGithubRepoId(987654321L)
				.orElseThrow();

		assertEquals("DevFlow", retrievedRepository.getName());

		assertEquals(
				savedUser.getId(),
				retrievedRepository.getUser().getId()
		);

		var userRepositories =
				repositoryRepository.findAllByUser_Id(savedUser.getId());

		assertEquals(1, userRepositories.size());

		assertTrue(
				repositoryRepository.existsByGithubRepoId(987654321L)
		);
	}


	// TEST 3: PULL REQUEST

	@Test
	void shouldSavePullRequestAndAssociateWithRepository() {

		User user = new User(
				76543210L,
				"pull_request_test_user",
				"pullrequest_test@example.com",
				"https://example.com/avatar.png"
		);

		User savedUser = userRepository.saveAndFlush(user);

		Repository repository = new Repository(
				765432109L,
				"DevFlow",
				"pull_request_test_user/DevFlow",
				"AI-powered code review platform",
				"https://github.com/pull_request_test_user/DevFlow",
				"main",
				false,
				savedUser
		);

		Repository savedRepository =
				repositoryRepository.saveAndFlush(repository);

		LocalDateTime now = LocalDateTime.now();

		PullRequest pullRequest = new PullRequest(
				876543210L,
				1,
				"Add authentication",
				"Implement GitHub authentication",
				"OPEN",
				"https://github.com/pull_request_test_user/DevFlow/pull/1",
				"pull_request_test_user",
				"feature/authentication",
				"main",
				now,
				now,
				savedRepository
		);

		PullRequest savedPullRequest =
				pullRequestRepository.saveAndFlush(pullRequest);

		assertNotNull(savedPullRequest.getId());

		PullRequest retrievedPullRequest =
				pullRequestRepository
						.findByGithubPrId(876543210L)
						.orElseThrow();

		assertEquals("Add authentication", retrievedPullRequest.getTitle());
		assertEquals(1, retrievedPullRequest.getNumber());
		assertEquals("OPEN", retrievedPullRequest.getState());

		assertEquals(
				savedRepository.getId(),
				retrievedPullRequest.getRepository().getId()
		);

		var repositoryPullRequests =
				pullRequestRepository.findAllByRepository_Id(
						savedRepository.getId()
				);

		assertEquals(1, repositoryPullRequests.size());

		assertTrue(
				pullRequestRepository.existsByGithubPrId(876543210L)
		);
	}


	// TEST 4: REVIEW

	@Test
	void shouldSaveReviewAndAssociateWithPullRequest() {

		User user = new User(
				11111111L,
				"review_test_user",
				"review@example.com",
				"https://example.com/avatar.png"
		);

		User savedUser = userRepository.saveAndFlush(user);

		Repository repository = new Repository(
				111111111L,
				"DevFlow",
				"review_test_user/DevFlow",
				"Test repository",
				"https://github.com/review_test_user/DevFlow",
				"main",
				false,
				savedUser
		);

		Repository savedRepository =
				repositoryRepository.saveAndFlush(repository);

		LocalDateTime now = LocalDateTime.now();

		PullRequest pullRequest = new PullRequest(
				222222222L,
				1,
				"Add login feature",
				"Implement login functionality",
				"OPEN",
				"https://github.com/review_test_user/DevFlow/pull/1",
				"review_test_user",
				"feature/login",
				"main",
				now,
				now,
				savedRepository
		);

		PullRequest savedPullRequest =
				pullRequestRepository.saveAndFlush(pullRequest);

		Review review = new Review(savedPullRequest, "COMPLETED");

		review.setSummary("Code review completed successfully.");
		review.setOverallVerdict("APPROVED");

		Review savedReview = reviewRepository.saveAndFlush(review);

		assertNotNull(savedReview.getId());

		assertEquals(
				savedPullRequest.getId(),
				savedReview.getPullRequest().getId()
		);

		var reviews = reviewRepository.findAllByPullRequest_Id(
				savedPullRequest.getId()
		);

		assertEquals(1, reviews.size());

		assertEquals(
				1,
				reviewRepository.findAllByStatus("COMPLETED").size()
		);
	}


	// TEST 5: FINDING

	@Test
	void shouldSaveFindingAndAssociateWithReview() {

		User user = new User(
				33333333L,
				"finding_test_user",
				"finding@example.com",
				"https://example.com/avatar.png"
		);

		User savedUser = userRepository.saveAndFlush(user);

		Repository repository = new Repository(
				333333333L,
				"DevFlow",
				"finding_test_user/DevFlow",
				"Test repository",
				"https://github.com/finding_test_user/DevFlow",
				"main",
				false,
				savedUser
		);

		Repository savedRepository =
				repositoryRepository.saveAndFlush(repository);

		LocalDateTime now = LocalDateTime.now();

		PullRequest pullRequest = new PullRequest(
				444444444L,
				1,
				"Add database connection",
				"Implement database connection",
				"OPEN",
				"https://github.com/finding_test_user/DevFlow/pull/1",
				"finding_test_user",
				"feature/database",
				"main",
				now,
				now,
				savedRepository
		);

		PullRequest savedPullRequest =
				pullRequestRepository.saveAndFlush(pullRequest);

		Review review = new Review(savedPullRequest, "COMPLETED");

		Review savedReview = reviewRepository.saveAndFlush(review);

		Finding finding = new Finding(
				savedReview,
				"HIGH",
				"SECURITY",
				"Hardcoded database password",
				"Database credentials should not be hardcoded.",
				"src/main/resources/application.properties",
				10,
				10,
				"Use environment variables to store credentials."
		);

		Finding savedFinding = findingRepository.saveAndFlush(finding);

		assertNotNull(savedFinding.getId());

		assertEquals(
				savedReview.getId(),
				savedFinding.getReview().getId()
		);

		var findings = findingRepository.findAllByReview_Id(
				savedReview.getId()
		);

		assertEquals(1, findings.size());

		assertEquals("HIGH", savedFinding.getSeverity());

		assertEquals(
				1,
				findingRepository.countByReview_Id(savedReview.getId())
		);
	}


	// TEST 6: ISSUE

	@Test
	void shouldSaveIssueAndAssociateWithRepository() {

		User user = new User(
				55555555L,
				"issue_test_user",
				"issue@example.com",
				"https://example.com/avatar.png"
		);

		User savedUser = userRepository.saveAndFlush(user);

		Repository repository = new Repository(
				555555555L,
				"DevFlow",
				"issue_test_user/DevFlow",
				"Test repository",
				"https://github.com/issue_test_user/DevFlow",
				"main",
				false,
				savedUser
		);

		Repository savedRepository =
				repositoryRepository.saveAndFlush(repository);

		LocalDateTime now = LocalDateTime.now();

		Issue issue = new Issue(
				666666666L,
				1,
				"Login API returns 500 error",
				"The login API fails with an internal server error.",
				"OPEN",
				"issue_test_user",
				"https://github.com/issue_test_user/DevFlow/issues/1",
				savedRepository,
				now,
				now
		);

		Issue savedIssue = issueRepository.saveAndFlush(issue);

		assertNotNull(savedIssue.getId());

		Issue retrievedIssue = issueRepository
				.findByGithubIssueId(666666666L)
				.orElseThrow();

		assertEquals(
				"Login API returns 500 error",
				retrievedIssue.getTitle()
		);

		assertEquals(
				savedRepository.getId(),
				retrievedIssue.getRepository().getId()
		);

		var issues = issueRepository.findAllByRepository_Id(
				savedRepository.getId()
		);

		assertEquals(1, issues.size());

		assertTrue(
				issueRepository.existsByGithubIssueId(666666666L)
		);

		assertEquals("OPEN", retrievedIssue.getState());
	}
}
