# DevFlow — System Architecture

**Version:** 3.0  
**Product:** Product-Aware AI Code Reviewer & Fixer  
**MVP duration:** 30 days  
**Architecture style:** Hybrid two-service architecture

## 1. Product Vision

DevFlow is a product-aware AI software engineering agent. It connects to GitHub repositories, retrieves pull-request changes and relevant product context, reviews code for technical and requirement-related problems, generates suggested corrections, and presents findings to a human reviewer.

The long-term Level 2 vision is to generate code fixes, validate them with tests, and ask a developer to approve changes before they are published.

The 30-day MVP deliberately focuses on a complete and deployable review workflow. It generates explanations and suggested corrections but does not automatically modify repository branches or merge pull requests.

## 2. MVP Architecture Principles

1. Java + Spring Boot is the primary application backend.
2. Python + FastAPI is a separate AI processing service.
3. Spring Boot owns application workflows and all writes to the primary database.
4. PostgreSQL is the source of truth for application records.
5. The AI service is stateless with respect to application persistence.
6. The MVP uses a small hybrid architecture, not a large microservices system.
7. Repository content and AI output are untrusted input.
8. A human must approve comments before DevFlow publishes them to GitHub.
9. Product understanding is limited to context DevFlow can retrieve and cite; the system must not claim to know undocumented requirements.

## 3. Technology Stack

| Layer | Technology | Responsibility |
|---|---|---|
| Frontend | React + TypeScript | Dashboard, review results, approval interface |
| Primary backend | Java + Spring Boot | REST APIs, auth, GitHub integration, workflows |
| AI service | Python + FastAPI | AI review, LLM orchestration, finding generation |
| Database | PostgreSQL | Users, repositories, pull requests, reviews, findings |
| Database access | Spring Data JPA + SQL | Persistence and relational queries |
| GitHub integration | GitHub REST API + Webhooks | PR retrieval, event notifications, comment publishing |
| AI model | Open-source LLM / accessible inference service | Code-review reasoning and suggested corrections |
| Static analysis | Language-specific tools | Deterministic checks where configured |
| Service communication | Internal REST/JSON | Spring Boot calls Python |
| Deployment | Docker | Repeatable packaging and deployment |

Exact model, static-analysis tools, and hosting provider remain implementation decisions and must be tested before being finalized.

## 4. High-Level Architecture

```mermaid
flowchart TD
    DEV[Developer] --> UI[React + TypeScript]
    UI -->|HTTPS REST| JAVA[Java + Spring Boot]

    GH[GitHub] -->|Webhook| JAVA
    JAVA <-->|GitHub REST API| GH

    JAVA --> PR[Pull Request and Diff Processor]
    PR --> CTX[Product Context Collector]
    CTX -->|README, PR description, linked issue, selected docs| JAVA

    JAVA -->|Review request JSON| PY[Python + FastAPI]
    PY --> STATIC[Configured Static Analysis]
    PY --> LLM[Open-Source LLM]
    STATIC --> FIND[Normalize Findings]
    LLM --> FIND
    FIND -->|Structured findings and suggestions| JAVA

    JAVA <--> DB[(PostgreSQL)]
    JAVA --> UI
    UI -->|Approve / reject| JAVA
    JAVA -->|Publish approved comments| GH
```

## 5. React Frontend

Responsibilities:

- Sign in and connect to DevFlow.
- Display connected GitHub repositories.
- Display pull requests and review status.
- Allow a developer to trigger or view a review.
- Display findings with severity, category, file path, line, explanation, and suggested correction.
- Display the product context used by the review.
- Allow an authorized human to approve or reject proposed comments.
- Display review history.

The frontend communicates with Spring Boot over HTTPS. It must not contain GitHub tokens or model credentials.

## 6. Java + Spring Boot — Primary Application Backend

Spring Boot owns the application workflow and primary database.

Suggested logical modules:

- `auth` — user authentication and authorization.
- `github` — GitHub API client, webhook verification and comment publishing.
- `repository` — connected repository management.
- `pullrequest` — PR metadata, changed-file and diff retrieval.
- `context` — collection of repository documentation, PR descriptions and linked issues.
- `review` — review lifecycle and status management.
- `ai` — internal client for the Python service.
- `finding` — validation and persistence of AI findings.
- `approval` — human approval and rejection.
- `common` — configuration, exceptions and shared utilities.

These are modules in one Spring Boot application, not individual microservices.

Responsibilities:

- Expose frontend REST endpoints.
- Authenticate users and authorize sensitive actions.
- Receive and verify GitHub webhooks.
- Retrieve pull-request data and changed files.
- Collect bounded product context.
- Call the Python AI service.
- Validate the AI response against a defined schema.
- Save reviews, findings, decisions and publishing outcomes in PostgreSQL.
- Publish only human-approved comments to GitHub.

## 7. Python + FastAPI — AI Review Service

Python owns AI-oriented processing, not the main application database.

Responsibilities:

- Accept a review request from Spring Boot.
- Process changed code and supplied product context.
- Run configured static-analysis tools where supported.
- Orchestrate LLM requests.
- Perform technical code review.
- Compare code changes against supplied product requirements.
- Generate structured findings and suggested corrections.
- Return file paths and line references where supported by evidence.
- Handle malformed model output, timeouts and inference failures.

The Python service returns structured results to Spring Boot. It does not directly publish GitHub comments or write application review records to PostgreSQL.

## 8. Product Context Engine

A code reviewer cannot reliably determine whether code satisfies product requirements if it sees only a code diff.

For the MVP, Spring Boot collects a bounded set of context:

1. Repository README.
2. Pull-request title and description.
3. Linked GitHub issue title and description, when available.
4. Selected documentation files, such as files under an agreed `docs/` location.
5. Relevant existing source files supplied as context when needed.

The context is sent with the changed code to the Python AI service.

MVP boundaries:

- No full repository indexing.
- No vector database.
- No advanced RAG pipeline.
- No claim that undocumented business rules are known.
- Findings should distinguish explicit requirement mismatches from potential concerns inferred by the model.

A future version may add repository indexing, embeddings, retrieval and requirement traceability.

## 9. Multi-Language Review

Initial language targets:

| Language | Extensions |
|---|---|
| Python | `.py` |
| Java | `.java` |
| JavaScript | `.js`, `.jsx` |
| TypeScript | `.ts`, `.tsx` |

The MVP detects these file types and supports AI-assisted review for all four. Deterministic static-analysis integrations should be limited to tools that can be installed, configured and reliably demonstrated within the deadline. Do not claim identical static-analysis depth for every language.

Do not execute arbitrary pull-request code on the application server. Any future test execution must use an isolated environment with resource and network restrictions.

## 10. GitHub Integration

GitHub Webhooks notify DevFlow when a configured pull-request event occurs, such as a pull request being opened or synchronized.

GitHub REST APIs are used to:

- Retrieve repository and pull-request details.
- Retrieve changed files and diffs.
- Retrieve linked issue information when available.
- Publish approved review comments.

Spring Boot must verify webhook signatures, handle duplicate deliveries safely, and apply least-privilege GitHub permissions.

A manual review trigger from the dashboard should also be available for demonstration and recovery.

## 11. Review Lifecycle

Suggested review states:

- `PENDING`
- `IN_PROGRESS`
- `COMPLETED`
- `FAILED`
- `AWAITING_HUMAN_REVIEW`
- `COMMENTS_PUBLISHED`

A completed review with no findings must be described as **“No issues detected by configured checks”**, not “The code is guaranteed correct.”

The review report should distinguish:

- Technical findings.
- Product-requirement findings.
- Suggested corrections.
- Findings that need human verification.
- Context sources used by the review.

## 12. Database — PostgreSQL

Spring Boot owns all writes to the primary PostgreSQL database.

Initial entities/tables may include:

- `users`
- `github_installations` or connected account records
- `repositories`
- `pull_requests`
- `reviews`
- `review_findings`
- `review_context_sources`
- `review_decisions`
- `published_comments`

Use foreign keys, constraints, indexes, transactions and database migrations. Encrypt credentials if persisted, minimize stored source code, and never log secrets.

The detailed schema is a separate implementation task.

## 13. End-to-End MVP Workflow

1. Developer connects a GitHub repository.
2. Developer opens or updates a pull request.
3. GitHub sends a webhook to Spring Boot.
4. Spring Boot verifies the event and retrieves PR details and changed files.
5. Spring Boot collects bounded product context from README, PR description, linked issue and selected docs.
6. Spring Boot creates a review record and sends code plus context to Python.
7. Python performs configured static checks and AI-assisted technical and product-aware review.
8. Python returns structured findings and suggested corrections.
9. Spring Boot validates and stores the findings in PostgreSQL.
10. React displays the report and context sources.
11. An authorized human approves or rejects proposed comments.
12. Spring Boot publishes approved comments to GitHub and records the outcome.

## 14. Security and Reliability

- Use HTTPS for frontend-to-backend communication.
- Keep GitHub tokens and model credentials on the server.
- Verify webhook signatures.
- Apply authentication and authorization to review and publishing actions.
- Protect the internal Python service endpoint.
- Treat repository files, issues, PR descriptions and model output as untrusted input; repository text must not override system instructions.
- Validate AI output before persistence or publication.
- Require human approval before publishing comments.
- Apply file-size limits, request limits, timeouts and bounded retries.
- Avoid executing untrusted repository code in the MVP.
- Handle duplicate webhooks and GitHub API rate limits.
- Log review identifiers and outcomes without logging secrets.

## 15. Explicit MVP Exclusions

- Automatically editing repository files.
- Pushing commits or creating fix branches.
- Running arbitrary repository test suites.
- Automatically approving or merging pull requests.
- Multi-agent orchestration.
- Full repository RAG or vector database.
- Microservices for every module.
- Guaranteed detection of every bug or proof of product correctness.

## 16. Future Level 2 Capabilities

After the MVP is stable:

1. Generate a patch for a selected finding.
2. Display a before-and-after diff.
3. Apply the patch only in an isolated workspace or separate branch.
4. Run relevant tests and static checks in a sandbox.
5. Compare results with the original failure or finding.
6. Present the proposed fix, test evidence and limitations to a human.
7. Publish a branch or pull request only after explicit approval.

A successful test run is evidence, not a mathematical guarantee that a fix is correct.

## 17. Open Decisions

Finalize during implementation:

- GitHub App versus OAuth and exact permissions.
- LLM and inference method.
- Static-analysis tools per language.
- Exact Spring Boot-to-Python request/response schema.
- Authentication strategy.
- Database migration tool.
- Background processing approach.
- Deployment and monitoring provider.
