# DevFlow — Backend API Contracts

## 1. Overview

The DevFlow backend uses REST APIs to manage connected repositories, pull requests, AI reviews, findings, and issues.

**Base URL:** `/api/v1`

**Format:** JSON

**Backend:** Java Spring Boot

**Database:** PostgreSQL

## 2. API Endpoints

### 2.1 Repository APIs

#### Get connected repositories

- Method: `GET`
- Endpoint: `/api/v1/repositories`
- Purpose: Retrieve repositories connected to the authenticated user.

Example response:

```json
{
  "data": [
    {
      "id": 1,
      "githubRepoId": 123456,
      "name": "DevFlow",
      "fullName": "owner/DevFlow",
      "defaultBranch": "main",
      "private": false
    }
  ]
}
```

#### Get repository details

- Method: `GET`
- Endpoint: `/api/v1/repositories/{repositoryId}`
- Purpose: Retrieve details of a connected repository.

### 2.2 Pull Request APIs

#### Get repository pull requests

- Method: `GET`
- Endpoint: `/api/v1/repositories/{repositoryId}/pull-requests`
- Purpose: Retrieve pull requests belonging to a repository.

#### Get pull request details

- Method: `GET`
- Endpoint: `/api/v1/pull-requests/{pullRequestId}`
- Purpose: Retrieve pull request metadata and details.

### 2.3 AI Review APIs

#### Start an AI code review

- Method: `POST`
- Endpoint: `/api/v1/pull-requests/{pullRequestId}/reviews`
- Purpose: Request an AI review for a pull request.

Example request:

```json
{
  "reviewType": "FULL"
}
```

Example response:

```json
{
  "reviewId": 101,
  "pullRequestId": 25,
  "status": "PENDING",
  "message": "Review request accepted."
}
```

The review process may be asynchronous. The response indicates that the request was accepted, not that the review has completed.

#### Get pull request reviews

- Method: `GET`
- Endpoint: `/api/v1/pull-requests/{pullRequestId}/reviews`
- Purpose: Retrieve review history for a pull request.

#### Get review details

- Method: `GET`
- Endpoint: `/api/v1/reviews/{reviewId}`
- Purpose: Retrieve review status, summary, and verdict.

### 2.4 Finding APIs

#### Get findings for a review

- Method: `GET`
- Endpoint: `/api/v1/reviews/{reviewId}/findings`
- Purpose: Retrieve findings generated during a review.

Example response:

```json
{
  "reviewId": 101,
  "findings": [
    {
      "id": 1,
      "severity": "HIGH",
      "category": "SECURITY",
      "title": "Potential SQL injection",
      "filePath": "src/main/java/Example.java",
      "startLine": 42,
      "endLine": 45,
      "recommendation": "Use parameterized queries."
    }
  ]
}
```

### 2.5 Issue APIs

#### Get repository issues

- Method: `GET`
- Endpoint: `/api/v1/repositories/{repositoryId}/issues`
- Purpose: Retrieve issues associated with a repository.

## 3. Health API

The Spring Boot Actuator health endpoint is currently available:

- Method: `GET`
- Endpoint: `/actuator/health`
- Purpose: Check application health.

## 4. Common HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 | Request successful |
| 201 | Resource created |
| 202 | Request accepted for asynchronous processing |
| 400 | Invalid request |
| 401 | Authentication required |
| 403 | Access forbidden |
| 404 | Resource not found |
| 409 | Resource conflict |
| 422 | Request validation failed, if adopted |
| 500 | Internal server error |
| 502 | External service failure |

## 5. API Design Rules

1. Use nouns for resource names.
2. Use HTTP methods according to their intended operations.
3. Use JSON for request and response bodies.
4. Use path variables to identify resources.
5. Return meaningful HTTP status codes.
6. Do not expose internal exception details to clients.
7. Validate user access to repositories and pull requests before returning or modifying data.
8. Keep AI review execution separate from the HTTP request lifecycle when processing takes significant time.

## 6. Implementation Status

These endpoints are proposed API contracts for the DevFlow MVP. They are not yet implemented or verified.

The Actuator health endpoint has been tested successfully.