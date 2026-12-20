# AI Skill Gap and Learning Roadmap Generator

A Spring Boot application for IT freshers. Choose a target role (Java Backend Developer, Full Stack Java Developer, DevOps Engineer, Data Analyst, QA Automation Engineer), list the skills you already have, and get:

- a weighted **readiness score** for the role,
- the list of **matched and missing skills** (core, important, nice to have),
- a **week-by-week learning roadmap** that fits your weekly hours and deadline.

The roadmap is written by an LLM through **Spring AI** (structured output mapped to a Java record). If the AI is disabled, unavailable, or returns something unusable, a built-in **rule-based planner** produces the plan, so the app always works.

## How it works

```
POST /api/analyses
   |
   v
SkillNormalizer      "springboot", "Spring-Boot" -> "Spring Boot"
   |
GapAnalysisService   compare with role requirements, weighted score (CORE 3, IMPORTANT 2, NICE 1)
   |
RoadmapService  --(app.ai.enabled=true)--> AiRoadmapGenerator (Spring AI ChatClient -> Roadmap record)
   |                                         |  fails or empty?
   |                                         v
   +----------------------------------> RuleBasedRoadmapGenerator
   |
AnalysisService      saves result to the database, returns JSON
```

Model output is never trusted blindly: `RoadmapService.sanitize` caps the number of weeks and the hours per week.

## Tech stack

Java 21, Spring Boot 3.4, Spring AI 1.0 (OpenAI-compatible), Spring Data JPA, H2 (default) or PostgreSQL, Bean Validation, springdoc OpenAPI (Swagger UI), JUnit 5, MockMvc, Docker, GitHub Actions.

## Run it

Requirements: JDK 21 and Maven.

```bash
mvn spring-boot:run
```

Open http://localhost:8080 for the web UI and http://localhost:8080/swagger-ui.html for the API docs. Data is stored in `./data` (H2 file database).

### Turn on the AI planner

```bash
export OPENAI_API_KEY=sk-...
export AI_ENABLED=true
mvn spring-boot:run
```

Optional: `OPENAI_MODEL` (default `gpt-4o-mini`).

To run a free local model instead, replace the `spring-ai-starter-model-openai` dependency in `pom.xml` with `spring-ai-starter-model-ollama`, set `spring.ai.ollama.chat.options.model` (for example `llama3.2`) and keep `AI_ENABLED=true`.

### Docker (app + PostgreSQL)

```bash
docker compose up --build
```

Create a `.env` file next to `docker-compose.yml` with `AI_ENABLED=true` and `OPENAI_API_KEY=...` to use the AI planner.

## API

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/roles` | Supported roles and their required skills |
| POST | `/api/analyses` | Create an analysis and roadmap |
| GET | `/api/analyses/{id}` | Fetch a saved analysis |
| GET | `/api/analyses` | 20 most recent analyses |

Example:

```bash
curl -X POST http://localhost:8080/api/analyses \
  -H "Content-Type: application/json" \
  -d '{
    "candidateName": "Asha",
    "targetRole": "Java Backend Developer",
    "skills": ["java", "springboot", "mysql", "git"],
    "weeklyHours": 10,
    "durationWeeks": 12
  }'
```

## Tests

```bash
mvn test
```

Covers skill normalization, gap scoring, the roadmap planner (hour and week limits, deferral, final portfolio and interview weeks) and the REST API (validation, 404, unknown role).

## Project layout

```
catalog/      roles, skills, learning resources (in-memory knowledge base)
dto/          request, response and Roadmap records (Roadmap is also the LLM output schema)
entity/       AnalysisRecord (JPA)
service/      normalizer, gap analysis, rule-based and AI planners, orchestration
web/          REST controllers and error handling
static/       single-page UI
```

## Ideas to extend it

- Add Spring Security with JWT so each user sees only their own analyses.
- Parse an uploaded resume (Apache Tika) to fill in the skills automatically.
- Move the skill catalog into database tables with an admin screen.
- Add real job listings per role and a "match to jobs" view.
- Add progress tracking: tick off weeks and recompute readiness.
