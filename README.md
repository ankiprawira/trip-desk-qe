# trip-desk-qe

A small flight desk used to practice quality engineering. Search a route, pick an airline fare, fill passenger identity, then pay. The booking stores the payment method and `PAID`. Card numbers typed on the payment page stay in the browser and are not sent to the API.

<img width="1440" height="778" alt="image" src="https://github.com/user-attachments/assets/c46766b3-a1ad-4fbf-8b96-ed258c93e8de" />

## Tech stack

- **API:** Java 17, Spring Boot 3.4, JDBC, Bean Validation, Actuator, Maven
- **Database:** PostgreSQL 16
- **UI:** React 18, React Router 6, Vite 6
- **UI tests:** Selenium 4, JUnit 5, Allure 2, Spring JDBC, PostgreSQL driver, Maven, Chrome

## Layout

- `app/` — Spring Boot API on port 8080
- `web/` — Vite React UI on port 5173, proxying `/api` to the API
- `tests/` — Selenium UI tests
- `docker-compose.yml` — Postgres 16

## Run

Install Java 17, Maven, Node.js, Docker, and Chrome. Start each part in its own terminal, from the repo root.

```bash
docker compose up -d
cd app && mvn spring-boot:run
cd web && npm install && npm run dev
```

Open http://localhost:5173. The API is http://localhost:8080 and Postgres is on localhost:5433 (`tripdesk` / `tripdesk`).

API routes: `GET /api/trips`, `GET /api/trips/{id}`, `POST /api/bookings`, `GET /api/bookings`. Health is `GET /actuator/health`.

## UI tests

Postgres, the API, and the UI need to be running. The suite books a flight in the browser, then checks the stored booking in Postgres (passenger, flight, payment method, and `PAID`).

```bash
cd tests && mvn test
```

The same run writes Allure results to `tests/target/allure-results`. Open the report with:

```bash
cd tests && mvn allure:serve
```

Point the suite at another UI with `-DbaseUrl=http://localhost:5173`. Headless Chrome is `-Dheadless=true`. The database connection is the same as the app: localhost:5433, database `tripdesk`, user `tripdesk`, password `tripdesk`.

## CI

The `tests` workflow in `.github/workflows/tests.yml` runs when you started from the Actions tab (**Run workflow**).

On `ubuntu-latest` it installs Java 17, Node 20, and Chrome, then starts the same three processes the suite needs:

1. Postgres with `docker compose up -d --wait`
2. The API with `mvn spring-boot:run`, waiting for `GET /actuator/health`
3. The web app with `npm ci` and `npm run dev`, waiting for http://localhost:5173

The tests then run with `BASE_URL=http://localhost:5173` and `HEADLESS=true`. If the API or the web app never responds, that step prints its log and the job stops before the tests.

The job uploads a `test-reports` artifact after the tests, including when they fail. It contains `tests/target/surefire-reports/` and `tests/target/allure-results/`. Download it from the run page. The Allure files are raw results; copy them into `tests/target/allure-results` and run `mvn allure:serve` to open the report.
