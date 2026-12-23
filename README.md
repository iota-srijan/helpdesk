# HelpDesk

A support-ticket inbox built with Spring Boot and JPA. Its list screen is a place
where the N+1 query problem shows up naturally: every row needs the ticket, its
customer, how many replies it has and when the last one came.

The page lets you load the same inbox in seven ways and see the SQL each one runs.

## Run it

You need Java 21. The database is in memory, so there is nothing else to install.

    .\mvnw.cmd spring-boot:run

Open http://localhost:8096. In IntelliJ, run `HelpdeskApplication` instead.

## What each way costs

One page of 20 tickets, from a table of 500:

| Way of loading | Queries | Entities loaded | |
|---|---|---|---|
| Plain query | 41 | 80 | the N+1 problem: 1 + 20 customers + 20 reply lists |
| Join fetch | 1 | 80 | |
| Entity graph | 1 | 80 | same SQL as join fetch, declared by annotation |
| Batch fetching | 3 | 80 | tickets, customers, replies |
| DTO projection | 1 | 0 | used by the real inbox |
| Paged join fetch, before Hibernate 7.4 | 1 | 1620 | reads the whole table |
| Ids first, then join fetch | 2 | 80 | the way around it on older versions |

With 50 tickets per page the plain query runs 101 queries. The others do not change.

## Where to look

| File | What it shows |
|---|---|
| `inbox/InboxRow.java` | `of(Ticket)`: the harmless-looking code that causes the N+1 |
| `inbox/InboxService.java` | all the ways to load the page, side by side |
| `ticket/TicketRepository.java` | the queries |
| `sql/` | counts SQL per request, adds an `X-Query-Count` header, logs a warning above 10 queries |
| `InboxQueryCountTest`, `TicketApiTest` | fail if the query count goes up |

## API

| Request | |
|---|---|
| `GET /api/tickets?page=0&size=20` | the inbox |
| `GET /api/tickets/{id}` | one ticket with its replies |
| `POST /api/tickets/{id}/replies` | add a reply, `{"message": "..."}` |
| `POST /api/tickets/{id}/close` | close a ticket; closed tickets refuse replies |
| `GET /api/lab/{loader}` | the inbox loaded one chosen way, with its SQL (demo only) |

There is no login. The data resets on every restart.
