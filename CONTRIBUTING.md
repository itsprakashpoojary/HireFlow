# Contributing to HireFlow

Thanks for your interest in improving HireFlow.

## Local setup

1. Fork and clone the repository.
2. Configure secrets via `hireflow-backend/scripts/set-env.ps1` (never commit this file).
3. Run backend and frontend as described in the root README.

## Guidelines

- Keep secrets out of Git (use environment variables).
- Prefer small, focused pull requests.
- Match existing package structure and naming on the backend.
- Keep Flutter UI free of networking details — use `ApiService`.
- Run `mvn -DskipTests compile` and `flutter analyze` before opening a PR.

## Pull requests

Include a short summary of what changed and how you tested it.
