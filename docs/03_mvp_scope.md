# DevFlow — MVP Scope

**Target:** A deployable product-aware AI code-review application within 30 days.

## 1. Product Goal

Build a working application that connects to GitHub, reviews pull requests using code changes and available product context, generates actionable findings and suggested corrections, and lets an authorized human approve comments before they are published.

The long-term product vision is Level 2: AI code reviewer and fixer. The 30-day MVP builds the review foundation and does not automatically modify repository branches.

## 2. Must-Have Features

| Feature | MVP acceptance criteria |
|---|---|
| GitHub connection | User can connect or configure a repository securely |
| Pull-request retrieval | App can retrieve PR metadata, changed files and diffs |
| Webhook handling | Opened or synchronized PR events can trigger review |
| Manual review trigger | User can start a review from the dashboard |
| Product context | Review receives README, PR title/description, linked issue when available, and selected docs |
| Language detection | Recognizes Python, Java, JavaScript and TypeScript files |
| AI review | Generates technical and product-context-aware findings for supported files |
| Finding structure | Each finding includes category, severity, explanation, file/line reference when available, and suggested correction |
| Review dashboard | Displays review status, findings and context sources |
| Human approval | Authorized user can approve or reject proposed comments |
| GitHub publishing | Only approved comments are published |
| Review history | Review records and decisions persist in PostgreSQL |
| Deployment | Working public application with setup and usage documentation |

## 3. Review Categories

- Potential bugs and logic errors.
- Security concerns.
- Code quality and maintainability.
- Performance concerns where evidence is available.
- Potential mismatch with explicit product requirements.
- Missing or inadequate validation where supported by context.

The application must distinguish a confirmed tool finding from an AI-suggested concern. It must not claim that code is guaranteed correct.

## 4. Language Scope

Initial languages:

- Python
- Java
- JavaScript
- TypeScript

MVP acceptance means the application can detect these file types and submit their diffs for AI-assisted review. Deterministic static-analysis integrations may be narrower and must be clearly documented. Do not promise identical analysis depth across languages.

## 5. Product Context Scope

Included:

- Repository README.
- Pull-request title and description.
- Linked GitHub issue title and description, when available.
- Selected documentation files from an agreed documentation location.

Excluded:

- Full repository indexing.
- Vector database and advanced RAG.
- Automatic discovery of every business rule.
- Guaranteed requirement traceability for undocumented behavior.

## 6. Suggested Fix Scope

Must-have: findings include an actionable explanation and a suggested correction, such as a corrected code snippet or guidance.

Stretch goal: generate a proposed patch for one selected finding and display a preview. Do not automatically apply or push it in the MVP.

## 7. Explicitly Out of Scope

- Automatic code modification in the user's branch.
- Automatic commits or fix branches.
- Running arbitrary repository tests or scripts.
- Automatic PR approval or merging.
- Multi-agent architecture.
- Full autonomous feature implementation.
- Advanced analytics and enterprise multi-tenancy.
- Support for every programming language.

## 8. 30-Day Delivery Plan

| Days | Focus | Deliverable |
|---|---|---|
| 1–3 | Requirements, architecture, GitHub/API learning, repo setup | Approved specifications and project skeleton |
| 4–8 | Spring Boot foundation, PostgreSQL, core entities, REST APIs | Backend with persistence |
| 9–12 | GitHub connection, webhook verification, PR and diff retrieval | Working GitHub integration |
| 13–16 | Python FastAPI service and service-to-service contract | Spring Boot can send a review request and receive structured results |
| 17–20 | Product context collection, language detection and AI review | Product-aware review pipeline |
| 21–23 | Finding validation, dashboard and human approval | Review report and approval workflow |
| 24–26 | Approved GitHub comment publishing, integration tests and security checks | End-to-end review lifecycle |
| 27–28 | Dockerization and deployment | Public working deployment |
| 29–30 | Bug fixes, documentation, demo and buffer | Stable MVP and GitHub README/demo |

## 9. Definition of Done

The MVP is complete when:

1. A user can connect a GitHub repository.
2. A pull request can trigger or be manually submitted for review.
3. DevFlow retrieves changed files and relevant product context.
4. Python AI service reviews supported changes and returns structured findings.
5. Spring Boot validates and stores the findings in PostgreSQL.
6. The dashboard displays the review report.
7. An authorized human can approve or reject comments.
8. Only approved comments are published to GitHub.
9. Review history is available.
10. The application is deployed and documented.

## 10. Scope Protection Rules

- Do not add a feature unless it supports the Definition of Done.
- Do not introduce microservices, Redis, vector databases or multi-agent orchestration without a demonstrated need.
- Do not execute untrusted repository code on the application server.
- Keep one end-to-end workflow working before adding optional features.
- If behind schedule, drop stretch goals before reducing testing, security, deployment or documentation.
