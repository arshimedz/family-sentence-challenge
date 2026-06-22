# Family Sentence Challenge — MVP

A tiny family game: someone posts a prompt like *"The funniest family member is ______"*,
everyone submits one answer, then everyone votes for their favorite. Results show 1st, 2nd,
3rd place by vote count. Answers are **not anonymous** — you always see who wrote what.

Built deliberately small: 4 entities (`User`, `Prompt`, `Answer`, `Vote`), no security
framework, no roles, no extra features.

## Tech stack
- Java 17
- Spring Boot 3 (Web + Data JPA)
- PostgreSQL
- Maven
- Plain HTML/CSS/JS frontend (served by Spring Boot itself — one app, one process)

## Project structure
```
family-sentence-challenge/
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/family/challenge/
    │   ├── FamilySentenceChallengeApplication.java
    │   ├── entity/        User, Prompt, Answer, Vote
    │   ├── repository/    UserRepository, PromptRepository, AnswerRepository, VoteRepository
    │   ├── dto/           Request/response objects for the REST API
    │   ├── service/       UserService, PromptService, AnswerService, VoteService
    │   ├── controller/    UserController, PromptController, AnswerController, VoteController
    │   └── exception/     GlobalExceptionHandler (clean JSON error messages)
    └── resources/
        ├── application.properties
        └── static/index.html   <- the whole frontend, one file
```

## 1. Create the database
```bash
psql -U postgres -c "CREATE DATABASE familydb;"
```
Tables (`users`, `prompts`, `answers`, `votes`) are created automatically on first run
because `spring.jpa.hibernate.ddl-auto=update` is set in `application.properties`.

If your local Postgres uses a different username/password/port, edit
`src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/familydb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

## 2. Run the app
```bash
mvn spring-boot:run
```
The app starts on **http://localhost:8080** — open that URL and the game UI loads
directly (no separate frontend server needed).

## 3. Play
1. Register a couple of accounts (e.g. "sara", "arshed", "omar").
2. Log in as one of them and add a prompt, e.g. *"The funniest family member is ______"*.
3. Log out / log back in as different users to submit different answers and cast votes.
4. Click **View results** on a prompt to see the ranked podium.

## API reference

| Method | Endpoint                       | Body / Notes                                |
|--------|--------------------------------|----------------------------------------------|
| POST   | `/api/users/register`          | `{ "username": "", "password": "" }`         |
| POST   | `/api/users/login`              | `{ "username": "", "password": "" }`         |
| POST   | `/api/prompts`                  | `{ "question": "" }`                         |
| GET    | `/api/prompts`                  | List all prompts, newest first               |
| POST   | `/api/answers`                  | `{ "userId": 1, "promptId": 1, "text": "" }`  |
| GET    | `/api/prompts/{id}/answers`     | All answers for a prompt (with author names) |
| POST   | `/api/votes`                    | `{ "userId": 1, "answerId": 5 }`              |
| GET    | `/api/prompts/{id}/results`     | Answers ranked by vote count (`rank` field)   |

## Design notes / intentional simplifications
- **No Spring Security / JWT** — login just checks the username/password against the
  database and returns the user's id and username. The frontend keeps that in memory
  for the session and sends `userId` along with requests that need it (submitting an
  answer, voting). This is intentionally minimal, as requested.
- **No roles** — anything described as "admin creates prompts" is implemented as: any
  logged-in user can create a prompt via `POST /api/prompts`. There's no separate admin
  account or permission check.
- **Passwords are stored as plain text** in the `password` column, matching the exact
  `User` entity spec (`id`, `username`, `password` — no extra hash/salt fields). Fine for
  a local family-game MVP; would need hashing before any real-world / public deployment.
- **One answer per user per prompt** is enforced both in `AnswerService` (a clear error
  message) and at the database level with a unique constraint on `(user_id, prompt_id)`.
- **One vote per user per prompt** is enforced in `VoteService` by checking whether the
  user has already voted on *any* answer belonging to that prompt.
