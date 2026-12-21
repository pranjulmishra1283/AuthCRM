# AuthCRM · Sales pipeline

[Try the interactive demo](https://authcrm-pranjul.cherishedbulb128.chatgpt.site) · [Java test runs](../../actions)

Track a lead from first contact to a won deal. Add a company and a whole-rupee quote, change its stage, and watch the open pipeline and won revenue recalculate. Remove a deal to see the totals adjust.

**Demo scope** — The public demo uses sample data and browser storage. The Spring Boot version in this repository uses the REST API and isolates data by HTTP session. Refreshing preserves the session, while a server restart clears it. Neither version implements user accounts. Use fictional data only.

## Run locally

With Java 21 and Maven 3.9 installed, run:

```sh
mvn verify
mvn spring-boot:run
```

Open http://localhost:8080. Spring serves the UI and API on the same origin. Use a private window to try a second session.

| Request | Behavior |
| --- | --- |
| GET /api/deals | Return a snapshot keyed by UUID |
| POST /api/deals | Create a deal with company, amount and stage |
| PATCH /api/deals/{id}?stage=Won | Move a deal to Lead, Proposal or Won |
| DELETE /api/deals/{id} | Remove a deal |

Example using a session cookie:

```sh
curl -c cookies.txt -H 'Content-Type: application/json' -d '{"company":"Example","amount":5000,"stage":"Lead"}' http://localhost:8080/api/deals
curl -b cookies.txt http://localhost:8080/api/deals
```

The pipeline synchronizes mutations within a session and returns copies for reads. Tests cover stage movement, deletion, missing IDs and separate pipeline instances.
