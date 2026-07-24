# Secure Movie Library & Background Rating Aggregation

A Spring Boot REST API for managing a movie catalog, with movie ratings
enriched asynchronously from the OMDb API after creation.

## External rating API

**OMDb API** (omdbapi.com) was used to source ratings. A movie's title is
sent as a query parameter; OMDb returns JSON including the IMDb rating,
which is extracted and stored locally. The free tier allows 1,000 requests
per day, which comfortably covers development and demo use.

## Authentication & authorization

Security is implemented with Spring Security using HTTP Basic
authentication and two roles, `ADMIN` and `USER`.

Users are defined in-memory via `InMemoryUserDetailsManager` rather than
persisted in the database. This is a deliberate scope decision: the brief
requires role-based access control, not user registration or management,
so in-memory accounts satisfy the requirement without adding unnecessary
complexity. A production version would persist users in the database via
a custom `UserDetailsService`.

Authorization is enforced centrally in `SecurityFilterChain` using
path-based rules:

- `GET` requests on `/api/movies/**` — accessible to both `ADMIN` and `USER`
- All other methods (`POST`, `PUT`, `DELETE`) on `/api/movies/**` — `ADMIN` only

Authorization happens in the security filter chain, before a request ever
reaches a controller — controller methods contain no security logic
themselves.

## Asynchronous rating enrichment

When a movie is created, the response is returned immediately with
`rating: null`. Separately, an asynchronous method call is triggered to
fetch and store the rating in the background, so the client is never kept
waiting on an external API call.

This is implemented with Spring's `@Async` support:

- `@EnableAsync` is declared in `AsyncConfig`, enabling async method
  execution across the application.
- A dedicated `ThreadPoolTaskExecutor` bean (`ratingExecutor`) is defined
  with a core pool of 2 threads, a max of 5, and a queue capacity of 50,
  so enrichment work runs on background threads rather than the request
  thread.
- `RatingEnrichmentServiceImpl.enrichRating()` is annotated `@Async`,
  calls OMDb via `RestTemplate`, and saves the parsed rating back to the
  movie via the repository.
- Errors (network failure, timeout, movie not found on OMDb) are caught
  and logged inside the async method itself, since exceptions thrown from
  a `void` async method are otherwise silently discarded by Spring with no
  caller to propagate them to.

`RestTemplate` (synchronous) was chosen over `WebClient` (reactive,
non-blocking): since the OMDb call already runs inside an `@Async`
background thread, blocking that thread while waiting on OMDb has no
impact on the client's request thread, which has already returned its
response.

## Architecture & data flow

The project follows a layered structure — controller → service →
repository — with DTO/entity mapping handled at the controller layer:

1. `MovieRestController` receives the request, validates the request
   body, and uses `MovieMapper` to convert the incoming `MovieRequestDTO`
   into a `Movie` entity.
2. `MovieServiceImpl` receives and returns `Movie` entities only — it
   holds business logic (e.g. triggering enrichment on creation) without
   any awareness of the API's DTO shape.
3. `MovieRepository` (raw Hibernate `SessionFactory`) handles persistence,
   including the managed/detached entity lifecycle on update (`merge()`).
4. The controller maps the returned `Movie` back into a `MovieResponseDTO`
   before it's sent to the client.


### Why DTOs instead of exposing the entity directly

- **Validation** (`@NotBlank`, `@Min`/`@Max`, etc.) belongs on data coming
  in from a client, not on the entity itself, which should only represent
  what's actually persisted.
- **Decoupling** — a change to the database schema (e.g. renaming a
  column) doesn't have to break the API's public contract, and vice versa.
- **Control over exposure** — only fields explicitly mapped into the
  response DTO are ever serialized to the client; nothing on the entity is
  accidentally leaked.

## Architectural decisions

- **Layered architecture** (controller → service → repository) keeps
  HTTP handling, business logic, and persistence concerns separate.
- **Mapping at the controller layer**, not the service layer — see above.
- **RestTemplate over WebClient** — see Asynchronous rating enrichment.
- **Persistence via raw Hibernate `SessionFactory`** rather than Spring
  Data JPA repositories, consistent with prior project experience with
  entity lifecycle management (managed vs. detached entities, explicit
  `merge()` on update).
- **In-memory users over DB-backed users** — see Authentication section
  above.
- **Path-based authorization** — access
  rules are defined once, centrally, in the security filter chain.

## Testing

Unit tests cover the service layer (`MovieServiceImplTest`) using JUnit 5
and Mockito, verifying both return values and interactions with mocked
dependencies — repository calls, and that rating enrichment is triggered
on movie creation.

## API documentation

Swagger UI is available at `/swagger-ui.html`, including an "Authorize"
button for testing endpoints with Basic auth credentials directly from
the docs page.# movie-library