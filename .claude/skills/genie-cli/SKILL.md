---
name: git-spec-generator
description: >
  Analyzes a cloned Git repository and generates comprehensive specification
  documentation (architecture overview, API reference, data models, module
  breakdown, and developer onboarding guide). Use this skill whenever the user
  wants to document an existing codebase, generate a spec or technical overview
  from source code, reverse-engineer documentation, understand what a repo does,
  produce a README or architecture doc, or onboard onto an unfamiliar project.
  Trigger even if the user only says "document this repo", "what does this code
  do?", "generate a spec", "write docs for my project", or "help me understand
  this codebase".
---

# Git Repo → Spec Documentation Generator

Produces a professional, structured specification document from a local cloned
Git repository. The output covers architecture, modules, APIs, data models,
configuration, and a developer quickstart — everything a new contributor needs
to understand and work with the project.

---

## Step 0 — Locate the Repository

Before doing anything else, confirm the repo path.

- If the user supplied a path, verify it exists: `ls <path>` or `test -d <path>`.
- If not supplied, check common locations:
  ```bash
  ls ~/repos ~/projects ~/code /tmp 2>/dev/null | head -40
  ```
- If still not found, ask the user for the path. Do **not** proceed without a
  valid directory that contains a `.git` folder.

---

## Step 1 — Understand the Repository at a Glance

Run these commands to orient yourself before reading any source files.

```bash
# Identity & history
git -C <REPO> log --oneline -20
git -C <REPO> branch -a

# Top-level structure
find <REPO> -maxdepth 2 \
  -not -path '*/.git/*' \
  -not -path '*/node_modules/*' \
  -not -path '*/__pycache__/*' \
  -not -path '*/vendor/*' \
  | sort

# Language fingerprint
find <REPO> -type f | sed 's/.*\.//' | sort | uniq -c | sort -rn | head -20

# Existing documentation
find <REPO> -maxdepth 3 \( -iname 'README*' -o -iname '*.md' \
  -o -iname 'CONTRIBUTING*' -o -iname 'CHANGELOG*' \
  -o -iname 'openapi*' -o -iname 'swagger*' \) \
  -not -path '*/.git/*'
```

Read any existing README or top-level markdown files now — they may save you
significant analysis time.

---

## Step 2 — Deep Dive by Language / Framework

Select the relevant section below based on what you found in Step 1. Multiple
sections may apply (e.g., a Python backend + React frontend).

### 2A · Python Projects

```bash
# Entry points and package layout
cat <REPO>/setup.py <REPO>/pyproject.toml <REPO>/setup.cfg 2>/dev/null
cat <REPO>/requirements*.txt 2>/dev/null

# Module tree
find <REPO> -name '*.py' -not -path '*/__pycache__/*' | sort

# Public API surface (classes, functions, routes)
grep -rn 'def \|class \|@app\.\|@router\.\|@blueprint\.' <REPO> \
  --include='*.py' | grep -v test | head -80
```

### 2B · JavaScript / TypeScript Projects

```bash
cat <REPO>/package.json
cat <REPO>/tsconfig.json 2>/dev/null

# Detect framework
grep -E '"react"|"next"|"vue"|"nuxt"|"express"|"fastify"|"nest"' \
  <REPO>/package.json

# Route / page discovery
find <REPO>/src <REPO>/app <REPO>/pages -name '*.ts' -o -name '*.tsx' \
  -o -name '*.js' -o -name '*.jsx' 2>/dev/null | sort

# Exported functions / components
grep -rn 'export default\|export function\|export class\|export const' \
  <REPO>/src <REPO>/app 2>/dev/null | grep -v test | head -80
```

### 2C · Go Projects

```bash
cat <REPO>/go.mod <REPO>/go.sum 2>/dev/null | head -40
find <REPO> -name '*.go' | sort
grep -rn 'func \|type \|interface ' <REPO> --include='*.go' \
  | grep -v '_test.go' | head -80
```

### 2D · Rust Projects

```bash
cat <REPO>/Cargo.toml
find <REPO>/src -name '*.rs' | sort
grep -rn 'pub fn \|pub struct \|pub trait \|pub enum ' \
  <REPO>/src --include='*.rs' | head -80
```

### 2E · Other Languages / Polyglot

Adapt the patterns above. The key questions are always:
- What are the entry points?
- What are the major modules / packages?
- What does the public API look like?
- What are the main data structures?

---

## Step 3 — Collect Supporting Metadata

```bash
# Configuration files
find <REPO> -maxdepth 3 \( \
  -name '*.env*' -o -name '*.yaml' -o -name '*.yml' \
  -o -name '*.toml' -o -name '*.ini' -o -name '*.json' \
  \) -not -path '*/.git/*' -not -path '*/node_modules/*' | sort

# CI/CD
find <REPO> -name '*.github' -o -name '.circleci' \
  -o -name 'Jenkinsfile' -o -name 'Makefile' 2>/dev/null

# Docker / deployment
find <REPO> -name 'Dockerfile*' -o -name 'docker-compose*' | sort

# Database schemas / migrations
find <REPO> -path '*/migrations/*' -o -path '*/schema*' \
  -o -name '*.sql' | sort
```

Read the most important config files in full. Skim the others.

---

## Step 4 — Write the Spec Document

Now generate the spec. Write it as a single well-structured Markdown document.
Do **not** simply dump command output — synthesize, explain, and connect the dots.

Use this structure (adapt sections as needed for the project type):

---

```markdown
# <Project Name> — Specification & Architecture Document

> **Version**: derived from commit `<short SHA>` · **Generated**: <date>  
> **Purpose**: Authoritative technical reference for contributors and integrators.

---

## 1. Executive Summary

2–4 sentences: what this project does, who it's for, and what problem it solves.
State the primary language(s) and key frameworks.

---

## 2. Repository Layout

A commented directory tree (2–3 levels deep) explaining what lives where.

\`\`\`
<REPO>/
├── src/           # Application source code
│   ├── api/       # HTTP route handlers
│   ├── models/    # Domain models and DB layer
│   └── utils/     # Shared helpers
├── tests/         # Unit and integration tests
├── docs/          # Additional documentation
└── Makefile       # Common developer tasks
\`\`\`

---

## 3. Architecture Overview

Describe the high-level design: layers, major subsystems, data flow.
Include an ASCII or Mermaid diagram if it adds clarity.

\`\`\`mermaid
graph LR
  Client --> API
  API --> Service
  Service --> DB[(PostgreSQL)]
  Service --> Cache[(Redis)]
\`\`\`

---

## 4. Module / Package Reference

For each major module or package:

### 4.x `<module-name>`

| Item | Detail |
|------|--------|
| **Purpose** | What this module does |
| **Entry point** | `src/foo/main.py` |
| **Key exports** | `FooClient`, `process_event()` |
| **Dependencies** | Modules it imports from within the repo |

---

## 5. API Reference

*(Skip if not applicable — e.g., a CLI tool or library with no HTTP layer.)*

For each endpoint or exported function:

### `POST /api/v1/items`

**Description**: Creates a new item.

**Request body**:
\`\`\`json
{
  "name": "string (required)",
  "tags": ["string"]
}
\`\`\`

**Response** `201 Created`:
\`\`\`json
{ "id": "uuid", "created_at": "ISO8601" }
\`\`\`

---

## 6. Data Models

For each significant data structure, database table, or schema:

### `Item`

| Field | Type | Constraints | Description |
|-------|------|-------------|-------------|
| `id` | UUID | PK, auto | Unique identifier |
| `name` | string | required, ≤255 | Display name |
| `created_at` | timestamp | auto | Creation time |

---

## 7. Configuration Reference

All environment variables and configuration keys:

| Variable | Default | Required | Description |
|----------|---------|----------|-------------|
| `DATABASE_URL` | — | ✅ | PostgreSQL connection string |
| `LOG_LEVEL` | `INFO` | | Logging verbosity |
| `REDIS_URL` | `redis://localhost:6379` | | Cache backend |

---

## 8. Dependencies

### Runtime Dependencies

| Package | Version | Purpose |
|---------|---------|---------|
| `fastapi` | ^0.110 | Web framework |
| `sqlalchemy` | ^2.0 | ORM |

### Dev Dependencies

| Package | Version | Purpose |
|---------|---------|---------|
| `pytest` | ^8.0 | Test runner |

---

## 9. Developer Quickstart

Step-by-step instructions to get from zero to running tests locally:

\`\`\`bash
# 1. Clone and enter the repo
git clone <url> && cd <repo>

# 2. Install dependencies
pip install -e ".[dev]"   # or: npm install / cargo build

# 3. Configure environment
cp .env.example .env
# Edit .env with your local values

# 4. Run database migrations (if applicable)
make migrate

# 5. Start the development server
make dev

# 6. Run the test suite
make test
\`\`\`

---

## 10. Testing Strategy

Describe what's tested, how, and where:
- Unit tests: location, how to run, coverage target
- Integration tests: dependencies, how to run
- E2E tests (if any)

---

## 11. Deployment & CI/CD

Summarize the deployment model (Docker, serverless, bare-metal) and CI pipeline.
Note any environment-specific configuration.

---

## 12. Known Limitations & TODOs

List important open issues, architectural debt, or `TODO`/`FIXME` comments
found in the source that a new contributor should be aware of.

---

## 13. Glossary

Define domain-specific terms used throughout the codebase.

| Term | Definition |
|------|------------|
| `Widget` | Core unit of work in this system |
```

---

## Step 5 — Save and Present the Output

1. Save to `/mnt/user-data/outputs/<repo-name>-spec.md`
2. Call `present_files` with the output path.
3. Offer a brief summary: what was found, any gaps (e.g., no API layer, missing
   migrations), and suggestions for sections the user may want to expand.

---

## Quality Checklist

Before presenting the document, verify:

- [ ] Every major directory in the repo is mentioned somewhere
- [ ] No section is just raw grep output — everything is explained in prose
- [ ] Tables are used for APIs, configs, data models (not bullet lists)
- [ ] Mermaid diagram present if the architecture is non-trivial
- [ ] Quickstart commands are copy-pasteable and correct
- [ ] Sensitive values (passwords, keys) are redacted — never copied into the doc
- [ ] Document compiles cleanly as Markdown (no broken tables or code fences)

---

## Handling Edge Cases

**Monorepo**: Generate one spec per sub-project, or a single spec with a
"Packages" section — ask the user which they prefer.

**Private / obfuscated code**: Document the public interface and what can be
inferred; flag gaps explicitly.

**Very large repo (>500 files)**: Focus on the top-level packages and the most
active files (`git log --name-only -100`). Call out that the spec covers the
core subsystems and may not be exhaustive.

**No tests found**: Note this prominently in section 10 and suggest adding them.

**Existing docs**: Incorporate and extend rather than replace. Note what was
already documented vs. what was newly inferred.
