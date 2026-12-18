# DevFlow — Validation and Error Handling

## 1. Purpose

This document defines the validation rules and error-handling strategy for DevFlow's backend.

The objective is to ensure that invalid requests, database errors, external service failures, and AI review failures are handled consistently.

## 2. Input Validation

### 2.1 User

| Field | Validation |
|---|---|
| githubUserId | Required and unique |
| username | Required, maximum 100 characters |
| email | Optional, maximum 255 characters |
| avatarUrl | Optional, maximum 500 characters |

### 2.2 Repository

| Field | Validation |
|---|---|
| githubRepoId | Required and unique |
| name | Required, maximum 100 characters |
| fullName | Required, maximum 255 characters |
| description | Optional, maximum 1000 characters |
| htmlUrl | Optional, maximum 500 characters |
| defaultBranch | Optional, maximum 100 characters |
| user | Required existing user |

### 2.3 Pull Request

| Field | Validation |
|---|---|
| githubPrId | Required and unique |
| number | Required |
| title | Required, maximum 500 characters |
| state | Required, maximum 30 characters |
| repository | Required existing repository |
| htmlUrl | Optional, maximum 1000 characters |

### 2.4 Review

| Field | Validation |
|---|---|
| pullRequest | Required existing pull request |
| status | Required, maximum 30 characters |
| overallVerdict | Optional, maximum 30 characters |
| summary | Optional |

### 2.5 Finding

| Field | Validation |
|---|---|
| review | Required existing review |
| severity | Required, maximum 30 characters |
| category | Required, maximum 100 characters |
| title | Required, maximum 500 characters |
| filePath | Optional, maximum 1000 characters |
| startLine | Must be positive when provided |
| endLine | Must be positive when provided |
| recommendation | Optional |

### 2.6 Issue

| Field | Validation |
|---|---|
| githubIssueId | Required and unique |
| number | Required |
| title | Required, maximum 500 characters |
| state | Required, maximum 30 characters |
| repository | Required existing repository |

## 3. Validation Rules

The backend should:

1. Reject missing required fields.
2. Reject strings exceeding database column limits.
3. Validate email format when an email is provided.
4. Validate URL format when a URL is provided.
5. Ensure referenced database records exist.
6. Prevent duplicate GitHub IDs.
7. Ensure line numbers are positive.
8. Ensure `endLine` is not less than `startLine` when both are provided.
9. Validate review status and severity against the application's allowed values.
10. Validate that the requesting user is authorized to access the requested repository.

## 4. Error Response Format

All API errors should follow a consistent JSON structure.

Example:

```json
{
  "timestamp": "2026-12-18T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed.",
  "path": "/api/v1/repositories",
  "details": [
    {
      "field": "name",
      "message": "Name is required."
    }
  ]
}
```

The timestamp is illustrative. The actual implementation should generate it when the error occurs.

## 5. Error Categories

| Error | HTTP Status | Handling |
|---|---:|---|
| Invalid request | 400 | Return validation details |
| Missing authentication | 401 | Require authentication |
| Unauthorized resource access | 403 | Reject access |
| Resource not found | 404 | Return a meaningful message |
| Duplicate GitHub ID | 409 | Report resource conflict |
| External GitHub API failure | 502 | Report external dependency failure |
| AI service unavailable | 503 | Report service unavailability |
| Unexpected backend exception | 500 | Return generic error response |

## 6. Spring Boot Implementation Strategy

The backend should use:

- Jakarta Bean Validation annotations such as `@NotNull`, `@NotBlank`, `@Size`, `@Email`, and `@Positive`.
- `@Valid` to trigger request-body validation.
- `@RestControllerAdvice` for centralized exception handling.
- `@ExceptionHandler` for mapping exceptions to HTTP responses.
- Appropriate transaction boundaries for database operations.
- Structured application logging for troubleshooting.

Database constraints must remain in place even when application-level validation exists.

## 7. AI Review Error Handling

AI review execution should handle:

1. AI service unavailable.
2. Invalid or incomplete AI response.
3. Review processing timeout.
4. Unsupported file or language.
5. Failure while saving review findings.

A failed review should not be reported as successfully completed.

The review record should retain a meaningful status and the system should log enough information to diagnose the failure without exposing sensitive source code or credentials.

## 8. Security Considerations

- Never expose database passwords, GitHub tokens, or API keys in error messages.
- Do not return stack traces to API clients.
- Verify authorization before accessing repository and pull request data.
- Treat repository source code and AI-generated review content as untrusted input.
- Avoid logging access tokens or unnecessary sensitive information.

## 9. Implementation Status

This document defines the planned validation and error-handling approach. The rules will be implemented incrementally as the API layer is developed.