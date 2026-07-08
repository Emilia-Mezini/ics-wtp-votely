# Votely

**Author**: Emilia Mezini

## Project Description
**Votely** is a web-based poll management application. The application is designed for creating, participating in, or evaluating polls.

## Tech Stack

### Backend
* Java 25 with Spring Boot (version:4.0.6)
* Spring Data JPA for Database access
* Spring Security for authentication
* MariaDB for relational Database
* SpringDoc OpenAPI for API documentation
* Maven for dependency management

### Frontend
* React with hooks
* React Router for client-side routing
* Bootstrap 5.3.8 for responsive UI
* React Bootstrap Icons for UI icons
* Vite as a fast building tool
* ESLint for code quality

### Infrastructure
* Docker & Docker Compose for containerization
* Adminer for database management (port 7070)

## Project Structure

```
ics-wtp-votely/
├── votely-backend/                  # Spring Boot application
│   ├── src/main/java/oth/ics/wtp/votely/backend/
│   │   ├── controllers/             # REST API endpoints
│   │   ├── services/                # Business logic
│   │   ├── entities/                # JPA entity classes
│   │   ├── repositories/            # Data repositories
│   │   ├── dtos/                    # Data transfer objects
│   │   ├── errors/                  # Centralized error factory (ClientErrors)
│   │   ├── SecurityConfig.java
│   │   ├── SpringDocConfig.java
│   │   └── VotelyBackendApplication.java
│   ├── src/main/resources/application.properties
│   ├── src/test/java/...            # JUnit tests (H2 in-memory DB)
│   ├── db/                          # Development DB compose + data
│   ├── pom.xml
│   └── Dockerfile
├── votely-frontend/                 # React application
│   ├── src/
│   │   ├── api/                     # Backend API calls
│   │   ├── components/              # Reusable components
│   │   ├── context/                 # Auth and error contexts
│   │   ├── pages/                   # Page components
│   │   ├── routes/                  # Route configuration
│   │   ├── style/                   # Bootstrap theme overrides
│   │   └── util/                    # Date/expiry helpers
│   ├── public/                      # logo.png, favicon.svg, icons.svg
│   ├── nginx.conf
│   ├── package.json
│   └── Dockerfile
├── docker-compose.yml
├── .gitignore
└── README.md
```
## Use Cases

### User Registration and Authentication
New users can register with a unique username and password. Registered users log in with basic authentication and log out to end their session.

### Poll Creation
Logged-in users create polls with a title, description, due date, and a sequence of questions. Each question is one of three types: plain-text, boolean (yes/no), or numeric (1–5 scale).

### Poll Management
Poll creators can update the title, description, and due date of their polls, invite other users by username, finish the poll to prevent further participation, or delete the poll entirely.

### Poll Participation
Invited users see their pending polls sorted by due date and can answer all questions using controls matching each question type. Once submitted, the poll leaves their pending list.

### Poll Results
After finishing a poll, the creator can view individual participant answers as well as aggregate results — yes/no counts for boolean questions and averages for numeric questions.

### User Statistics
Each user has a personal statistics view showing their number of polls created, polls participated in, polls finished, and pending invitations.

## Getting Started

### Running Locally

```bash
# Build and start all services
docker-compose up -d --build

# Access the application:
# - Frontend: http://localhost
# - Backend API: http://localhost:8080
# - Adminer (DB UI): http://localhost:7070
# - API Docs: http://localhost:8080/swagger-ui/index.html
```
To stop all services, run `docker-compose down`.

## Database Schema

- **AppUser**: User accounts with username and password
- **Poll**: Polls with title, description, due date, creator, and finished flag
- **Question**: Individual questions belonging to a poll, with type (text, boolean, numeric) and text
- **Participation**: Link between a user and a poll they were invited to, with status (invited, participated)
- **Answer**: A participant's response to a single question

## API Documentation

The REST API is documented with OpenAPI/Swagger via SpringDoc. Full documentation is available at:

**http://localhost:8080/swagger-ui/index.html**

## Architectural Decisions

### Basic Authentication

Authentication is handled with Spring Security's HTTP Basic auth, backed by a custom `AppUserService` implementing `UserDetailsService`. Credentials are validated on every request against user records stored in the database.

### Stateless API

The security filter chain uses `SessionCreationPolicy.STATELESS` — the backend keeps no server-side session state, so every request carries its own Basic Auth credentials. This matches the stateless REST requirement and means the backend can be restarted without any session data to lose.

### Ownership-Based Authorization

Rather than modeling permissions with Spring Security roles, each service method that mutates or reads a poll's protected data (update, delete, finish, view results) explicitly compares the poll's `creator` against the currently authenticated user (e.g. `PollService.updatePoll`, `ParticipationService.verifyCreator`). This keeps the authorization logic visible and co-located with the business rule it protects, instead of spread across annotations.

### Centralized Error Handling

Backend business-rule violations are all constructed through a single `ClientErrors` factory class, which builds the appropriate `ResponseStatusException` (status code + message) and logs it in one place, so every service method that rejects a request gets consistent logging and a consistent JSON error body without repeating boilerplate. On the frontend, all API calls go through one `apiFetch` wrapper (`VotelyApi.js`) that extracts the server's error message and reports it to a single global error-toast handler, so individual components don't need their own try/catch or error-display logic.

### Enums for Fixed Domain Values

Question types (`PLAIN_TEXT`, `BOOLEAN`, `NUMERIC`) and participation states (`INVITED`, `PARTICIPATED`) are modeled as Java enums (`AnswerType`, `ParticipationStatus`) rather than separate lookup tables. This keeps the schema simpler and lets both backend and frontend switch on a known set of values.

### Cascading Deletes at the Database Level

Parent-child relationships that should not outlive their parent (a poll's questions, a poll's participations, a user's participations, a poll's own creator reference) are marked with Hibernate's `@OnDelete(CascadeType.CASCADE)`, so referential integrity is enforced by the database itself rather than by manual cleanup code scattered across services.

## Extra Features

Three extra features from the spec's list of examples were implemented:

### Expired Poll Indicator

Polls are displayed as expired both in the poll list and on the individual poll page when the current date has exceeded the due date. The expired state is computed on the frontend by comparing the poll's `dueDate` with the current time, so no database flag or backend change is needed.

### Client-Side Pagination

The poll overview shows at most 5 polls per page (both "My Polls" and "Pending Invitations" in `PollsPage`). A poll's questions are shown 5 per page everywhere they're listed: while creating (`CreatePollPage`), editing (`CreatorView`), answering (`ParticipantView`), and reviewing aggregate results after the poll is finished (`CreatorView`). A shared `Pagination` component and `PAGE_SIZE` constant keep the behavior consistent across all of them.

### User Statistics

A dedicated statistics page shows the current user's number of polls created, polls participated in, polls finished, and pending invitations. The data is provided by a new backend endpoint (`GET /users/me/statistics`) returning a `UserStatisticsDto`.

## Generative AI Usage

In accordance with Code of Conduct, this section documents the use of generative AI tools during the development of this project. The AI Tools were used as a pair-programming assistant. All code was reviewed and understood by the author.

### Tool Used

**Qwen** (3.7-Plus) (App) was used as a pair-programming assistant.

### Areas of Use

**Backend testing:** AI was used to help draft JUnit test cases for the controllers (`AppUserControllerTest`, `PollControllerTest`, `ParticipationControllerTest`). Typical prompts asked for test structure suggestions and coverage of edge cases such as unauthorized access and invalid input. The generated tests were reviewed, adapted to the actual controller signatures, and extended with additional cases where needed.

**Frontend implementation:** AI assisted with React component patterns, hook usage, and integrating `react-router` with the auth context. Prompts covered questions like how to conditionally render creator vs participant views, how to structure the `Pagination` component. Component structure and logic were adapted to fit the project's overall design.

**Styling:** AI was used to help build the `style.css` overrides for the purple color scheme and softened button styling. This included suggestions for Bootstrap CSS variable overrides and hover state handling.

