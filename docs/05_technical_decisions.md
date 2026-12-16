# DevFlow — Technical Decisions

**Project:** DevFlow — Product-Aware AI Code Reviewer & Fixer  
**Document:** `05_technical_decisions.md`  
**Version:** 1.0

## 1. Product Workflow

1. A developer updates code in their local project.
2. The developer pushes the changes to GitHub and creates or updates a Pull Request.
3. GitHub sends a configured webhook event to DevFlow.
4. The DevFlow backend verifies the event and retrieves Pull Request details and changed code.
5. DevFlow collects relevant available product context, such as README content, the Pull Request description, linked issues, and selected documentation.
6. The AI review service analyzes the code changes using the supplied context and configured analysis tools.
7. DevFlow generates findings describing potential bugs, security concerns, code-quality issues, and possible requirement mismatches.
8. DevFlow prepares a review report with explanations and suggested corrections.
9. The repository owner or an authorized reviewer is notified that the review is ready.
10. The authorized reviewer examines the findings and approves or rejects proposed comments.
11. DevFlow publishes only approved comments to GitHub.
12. DevFlow stores the review results, decisions, and publishing outcome.

**Important:** A completed review does not mean that the code is guaranteed to be correct. DevFlow reports what its configured checks detected. Human reviewers retain responsibility for approval.

## 2. Language and Framework Decisions

| Area | Decision | Reason |
|---|---|---|
| Primary backend | Java + Spring Boot | Build the main application backend and demonstrate enterprise Java development. |
| AI backend | Python + FastAPI | Use Python for LLM integration, AI processing, and code-review orchestration. |
| Frontend | React + TypeScript | Build an interactive review dashboard. |
| Database | PostgreSQL | Store structured application and review data. |
| Database language | SQL | Practice schema design, joins, constraints, transactions, and query optimization. |
| Java persistence | Spring Data JPA, with SQL where appropriate | Implement relational persistence while understanding the SQL generated and used. |
| GitHub integration | GitHub REST API | Retrieve PR details and changed files and publish approved comments. |
| Event notifications | GitHub Webhooks | Receive notifications when configured Pull Request events occur. |
| Service communication | Internal REST APIs with JSON | Connect Spring Boot to the Python AI service through a documented contract. |
| AI model | Open-source LLM or accessible inference service | Avoid making the MVP dependent on paid proprietary model APIs. |
| Deployment | Docker | Package services consistently for deployment. |

## 3. Architecture Decisions

### 3.1 Hybrid Backend

Use two backend services with distinct responsibilities:

- Java + Spring Boot is the primary application backend. It owns authentication, GitHub integration, application workflows, review management, and persistence.
- Python + FastAPI is the AI service. It owns AI review orchestration, LLM communication, and structured finding generation.

Do not duplicate the same business logic in both services.

### 3.2 Database Ownership

- PostgreSQL is the primary application database.
- Spring Boot owns writes to the main application database.
- The Python AI service returns structured results to Spring Boot and does not independently update application review records.

### 3.3 Architecture Style

Use a modular Spring Boot application plus one Python AI service. Do not create a separate microservice for every module during the 30-day MVP.

### 3.4 Product Context

For the MVP, collect bounded product context from:

- Repository README.
- Pull Request title and description.
- Linked GitHub issue details when available.
- Selected project documentation.

Do not build full repository indexing, a vector database, or advanced RAG in the initial 30 days.

### 3.5 Human Approval

DevFlow may generate review suggestions, but an authorized human must approve comments before they are published to GitHub. The MVP does not automatically approve or merge Pull Requests.

### 3.6 Code Fixing

The long-term product vision is Level 2: AI reviewer plus fixer.

For the MVP:
- Generate explanations and suggested corrections.
- A patch preview may be attempted as a stretch goal.
- Do not automatically modify a developer's branch or push commits.

For a future version:
- Generate a patch in an isolated workspace or separate branch.
- Run relevant tests and analysis in a controlled environment.
- Present the proposed change and validation evidence to a human.
- Publish changes only after explicit approval.

## 4. Reliability and Security Decisions

- Verify GitHub webhook signatures.
- Handle duplicate webhook deliveries safely.
- Keep credentials on the server side and protect stored tokens.
- Authenticate and authorize sensitive operations.
- Protect the internal Spring Boot-to-Python API.
- Apply request limits, file-size limits, timeouts, and bounded retries.
- Treat repository content and AI output as untrusted input.
- Do not execute arbitrary repository code in the MVP.
- Record review decisions and publishing outcomes.

## 5. MVP Scope Decisions

Included:

- GitHub repository connection.
- Pull Request retrieval and diff extraction.
- Python, Java, JavaScript, and TypeScript file recognition.
- AI-assisted technical and product-aware review.
- Bounded product-context collection.
- Structured findings and suggested corrections.
- Review dashboard and history.
- Human approval and approved GitHub comment publishing.
- PostgreSQL persistence and deployment.

Excluded from the MVP:

- Automatic branch modification and commits.
- Automatic Pull Request approval or merging.
- Full autonomous feature implementation.
- Multi-agent orchestration.
- Full repository RAG and vector database.
- Unnecessary microservices and distributed infrastructure.

## 6. Decisions to Finalize During Implementation

The following details are intentionally not fixed yet:

- GitHub App versus OAuth and exact permission scopes.
- Exact LLM and inference method.
- Static-analysis tools for each language.
- Final Spring Boot-to-Python request and response schema.
- Authentication and authorization implementation details.
- Database migration tooling.
- Background processing approach.
- Hosting, monitoring, and logging provider.

These choices will be made when the relevant implementation work begins and after testing practical constraints.
