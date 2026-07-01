# URL Shortener — interview challenge

Spring Boot 3 app that CRUDs shortened URLs and redirects them. MySQL + Spring Data JPA.

## Run

```bash
docker compose up -d          # starts MySQL on :3308 (root/root, db "urlshortener")
./mvnw spring-boot:run        # or: mvn spring-boot:run
```

Then open <http://localhost:8080> for the one-page UI.

DB credentials default to `root`/`root`; override with `DB_USERNAME` / `DB_PASSWORD` env vars.

## API

| Method | Path              | Description                          |
|--------|-------------------|--------------------------------------|
| GET    | `/api/urls`       | list all                             |
| GET    | `/api/urls/{id}`  | get one                              |
| POST   | `/api/urls`       | create — body `{ "originalUrl": "…" }` |
| PUT    | `/api/urls/{id}`  | update the target URL                |
| DELETE | `/api/urls/{id}`  | delete                               |
| GET    | `/{code}`         | 302 redirect to the target, counts the click |

## Layout

- `controller/` — `UrlController` (REST CRUD) + `RedirectController` (`/{code}`)
- `service/` — `UrlShortenerService` interface + `UrlShortenerServiceImpl`
- `repository/` — `ShortUrlRepository extends JpaRepository`
- `model/` — `ShortUrl` JPA entity
- `dto/` — `UrlRequest` (validated input) / `UrlResponse`

## Test

```bash
mvn test
```
