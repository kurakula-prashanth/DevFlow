# DevFlow — Product Requirements

**Project:** DevFlow — Product-Aware AI Code Reviewer & Fixer  
**Document:** `02_product_requirements.md`  
**Version:** 1.0

## 1. Purpose

This document defines what DevFlow must do (functional requirements) and the quality and operational expectations it should satisfy (non-functional requirements).

The requirements below are scoped to the 30-day MVP unless explicitly marked as future enhancements.

## 2. Functional Requirements

| ID | Requirement | Description | MVP |
|---|---|---|---|
| FR-01 | GitHub connection | Allow a user to connect or configure access to a GitHub repository securely. | Yes |
| FR-02 | Pull Request retrieval | Retrieve Pull Request metadata, changed files, and code diffs from GitHub. | Yes |
| FR-03 | Webhook handling | Receive and verify configured GitHub Pull Request events, including opened or updated PRs. | Yes |
| FR-04 | Manual review trigger | Allow a user to start a review from the DevFlow dashboard. | Yes |
| FR-05 | Language detection | Identify supported Python, Java, JavaScript, and TypeScript files. | Yes |
| FR-06 | Code analysis | Analyze changed code using configured language-aware tools and AI assistance. | Yes |
| FR-07 | Product context collection | Collect bounded context such as README, PR title and description, linked issue details when available, and selected documentation. | Yes |
| FR-08 | Technical review | Generate findings about potential bugs, security concerns, code quality, and other supported review categories. | Yes |
| FR-09 | Product-aware review | Compare code changes with explicitly available product requirements and identify possible mismatches. | Yes |
| FR-10 | Suggested corrections | Provide an explanation and actionable suggested correction for findings where possible. | Yes |
| FR-11 | Finding validation | Validate the structure of AI results and check file and line references where possible. | Yes |
| FR-12 | Review dashboard | Display review status, findings, severity, explanations, suggested corrections, and context sources. | Yes |
| FR-13 | Human approval | Allow an authorized reviewer to approve or reject proposed review comments. | Yes |
| FR-14 | GitHub comment publishing | Publish only comments approved by an authorized human. | Yes |
| FR-15 | Review history | Store and display previous review records and decisions. | Yes |
| FR-16 | Proposed patch generation | Generate a previewable code patch for a selected finding. | Stretch goal |
| FR-17 | Apply and validate fixes | Apply a patch in an isolated environment, run tests, and present the result for human approval. | Future |
| FR-18 | Automatic merge | Merge a Pull Request without human approval. | Out of scope |

## 3. Non-Functional Requirements

| ID | Category | Requirement |
|---|---|---|
| NFR-01 | Performance | Process normal-sized Pull Requests within a reasonable time and provide review status while processing. |
| NFR-02 | Security | Protect GitHub credentials and model credentials; never expose secrets in the frontend or logs. |
| NFR-03 | Authorization | Restrict review actions and GitHub comment publishing to authorized users. |
| NFR-04 | Reliability | Handle GitHub API failures, webhook duplicates, AI service errors, and timeouts gracefully. |
| NFR-05 | Maintainability | Keep Java application modules and the Python AI service clearly separated with documented interfaces. |
| NFR-06 | Scalability | Use modular design that can support additional repositories and users without unnecessary complexity in the MVP. |
| NFR-07 | Usability | Provide a clear dashboard with understandable findings, severity, status, and suggested corrections. |
| NFR-08 | Data integrity | Store review records and approval decisions consistently using database constraints and transactions. |
| NFR-09 | Auditability | Record review status changes, human decisions, and comment-publishing outcomes. |
| NFR-10 | Safety | Treat repository content and AI output as untrusted; do not execute arbitrary repository code in the MVP. |

## 4. Supported Languages

Initial language targets:

- Python (`.py`)
- Java (`.java`)
- JavaScript (`.js`, `.jsx`)
- TypeScript (`.ts`, `.tsx`)

The MVP must recognize these file types and support AI-assisted review. Deterministic static-analysis coverage may differ by language and must be documented accurately.

## 5. User Roles

| Role | Main permissions |
|---|---|
| Developer | Connect repositories, view reviews, request analysis |
| Authorized Reviewer | Inspect findings, approve or reject proposed comments |
| Repository Owner / Maintainer | Manage repository access and authorized review actions |

Exact role mapping and permissions will be finalized during authentication and GitHub integration implementation.

## 6. Acceptance Criteria for the MVP

The MVP is accepted when:

1. A user can connect a GitHub repository.
2. A Pull Request can trigger a review through a webhook or manual action.
3. DevFlow retrieves the changed files and relevant available product context.
4. The Python AI service returns structured review findings.
5. The Spring Boot backend validates and stores findings in PostgreSQL.
6. The dashboard displays review results and status.
7. An authorized human can approve or reject proposed comments.
8. Only approved comments are published to GitHub.
9. Review history is available.
10. The application is deployed and documented.

## 7. Assumptions and Limitations

- Product-aware review depends on available and relevant documentation and issue descriptions.
- AI findings may be incorrect or incomplete and require human judgment.
- The MVP does not guarantee detection of all bugs or proof of product correctness.
- The MVP does not automatically modify branches, commit fixes, approve PRs, or merge code.
