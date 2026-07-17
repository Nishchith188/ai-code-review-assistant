# CodeReviewAI

An AI-powered code review tool that analyzes GitHub pull requests and flags bugs, style issues, and missing test coverage — powered by Groq's LLaMA 3.3 API.

**Live app:** https://ai-code-review-assistant-ochre.vercel.app
**API:** https://ai-code-review-assistant-dq66.onrender.com

## What it does

Paste a GitHub PR link, and CodeReviewAI will:
- Fetch the PR's metadata and file diffs directly from GitHub's API
- Send the diff to an LLM for analysis, identifying potential bugs, code style issues, and missing test coverage
- Generate a concise, plain-English summary of what the PR actually changes
- Display everything in a clean, readable dashboard — no need to read the raw diff yourself

## Screenshots

> Add 1–2 screenshots here once available, e.g.:
> `![Analysis view](docs/screenshot-analysis.png)`

## Tech Stack

**Backend**
- Java 17, Spring Boot 3.2
- GitHub REST API (authenticated via Personal Access Token)
- Groq LLaMA 3.3 API for AI analysis
- Docker (deployed on Render)

**Frontend**
- React (Create React App)
- Deployed on Vercel

## How it works

1. User submits a GitHub PR URL (e.g. `https://github.com/owner/repo/pull/123`)
2. Backend parses the URL and calls GitHub's API to fetch:
   - PR title and metadata
   - List of changed files with diffs (patches)
3. The diff content is sent to Groq's LLaMA 3.3 model with a structured prompt asking it to identify bugs, style issues, and missing tests
4. A second call generates a 2–3 sentence summary of the PR's intent
5. Results are parsed and returned as structured JSON, then rendered in the React frontend

## Running locally

**Backend**
```bash
cd backend
export GROQ_API_KEY=your_groq_key
export GITHUB_TOKEN=your_github_token   # optional, raises GitHub API rate limit from 60/hr to 5000/hr
mvn spring-boot:run
```
Runs on `http://localhost:8081`

**Frontend**
```bash
cd frontend
npm install
npm start
```
Runs on `http://localhost:3000`. Set `REACT_APP_API_URL` in a `.env` file to point at your backend if not using the default `localhost:8081/api`.

## API

**POST** `/api/review/analyze`

Request body:
```json
{ "prUrl": "https://github.com/owner/repo/pull/123" }
```

Response:
```json
{
  "repo": "owner/repo",
  "prNumber": 123,
  "prTitle": "...",
  "filesChanged": [ { "fileName": "...", "additions": 0, "deletions": 0, "patch": "..." } ],
  "issues": [ "..." ],
  "summary": "..."
}
```

## Notes

- Only public GitHub repositories are supported.
- The backend runs on Render's free tier, which spins down after inactivity — the first request after idle time may take 20–30 seconds to respond.