# DevFlow — Database ER Diagram

## 1. Overview

DevFlow uses PostgreSQL to store users, connected repositories, pull requests, AI code reviews, review findings, and GitHub issues.

## 2. Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ REPOSITORIES : owns
    REPOSITORIES ||--o{ PULL_REQUESTS : contains
    REPOSITORIES ||--o{ ISSUES : contains
    PULL_REQUESTS ||--o{ REVIEWS : receives
    REVIEWS ||--o{ FINDINGS : produces

    USERS {
        bigint id PK
        bigint github_user_id UK
        varchar username
        varchar email
        varchar avatar_url
        timestamp created_at
        timestamp updated_at
    }

    REPOSITORIES {
        bigint id PK
        bigint github_repo_id UK
        varchar name
        varchar full_name
        text description
        varchar html_url
        varchar default_branch
        boolean is_private
        bigint user_id FK
        timestamp created_at
        timestamp updated_at
    }

    PULL_REQUESTS {
        bigint id PK
        bigint github_pr_id UK
        integer number
        varchar title
        text body
        varchar state
        varchar html_url
        varchar author_login
        varchar source_branch
        varchar target_branch
        timestamp github_created_at
        timestamp github_updated_at
        bigint repository_id FK
        timestamp created_at
        timestamp updated_at
    }

    ISSUES {
        bigint id PK
        bigint github_issue_id UK
        integer number
        varchar title
        text body
        varchar state
        varchar author_login
        varchar html_url
        bigint repository_id FK
        timestamp github_created_at
        timestamp github_updated_at
        timestamp created_at
        timestamp updated_at
    }

    REVIEWS {
        bigint id PK
        bigint pull_request_id FK
        varchar status
        text summary
        varchar overall_verdict
        timestamp started_at
        timestamp completed_at
        timestamp created_at
        timestamp updated_at
    }

    FINDINGS {
        bigint id PK
        bigint review_id FK
        varchar severity
        varchar category
        varchar title
        text description
        varchar file_path
        integer start_line
        integer end_line
        text recommendation
        timestamp created_at
    }
```

## 3. Relationship Explanation

| Relationship | Cardinality | Explanation |
|---|---|---|
| User → Repository | One-to-Many | A user can own multiple connected repositories. |
| Repository → Pull Request | One-to-Many | A repository can contain multiple pull requests. |
| Repository → Issue | One-to-Many | A repository can contain multiple issues. |
| Pull Request → Review | One-to-Many | A pull request can receive multiple AI reviews over time. |
| Review → Finding | One-to-Many | A review can produce multiple code findings. |

## 4. Database Constraints

- Every entity uses a generated primary key.
- GitHub IDs are unique.
- Repository ownership is represented by `user_id`.
- Pull requests and issues reference their parent repository.
- Reviews reference their pull request.
- Findings reference their review.
- Required fields use NOT NULL constraints.
- Repository and GitHub object relationships use foreign keys.

Additional uniqueness constraints:

- `repositories.github_repo_id`
- `pull_requests.github_pr_id`
- `pull_requests(repository_id, number)`
- `issues.github_issue_id`
- `issues(repository_id, number)`

## 5. Design Considerations

1. Internal database IDs are separate from GitHub IDs.
2. Foreign keys maintain referential integrity.
3. Multiple reviews are supported for a pull request, allowing future re-review functionality.
4. Findings are stored separately so that individual code-review results can be displayed and filtered.
5. Creation and update timestamps help track record history.

## 6. Status

The six entity classes and six Spring Data JPA repository interfaces have been created. Database integration tests have passed successfully.