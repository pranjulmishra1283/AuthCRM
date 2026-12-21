# AuthCRM · Sales pipeline

[Try the live Spring Boot demo](https://authcrm-pranjul.onrender.com) · [Java test runs](../../actions)

[The Application is live](https://authcrm-pranjul.onrender.com/)

Track a lead from first contact to a won deal. Add a company and a whole-rupee quote, change its stage, and watch the open pipeline and won revenue recalculate. Remove a deal to see the totals adjust.

**Try it** — Add a ₹50,000 lead, move it to Won, then refresh. With the sample data, won revenue rises from ₹64,000 to ₹1,14,000.

**Hosting and data** — Render runs the Java 21 application in Docker. The first visit after inactivity can take about a minute. Spring Boot serves the frontend and REST API together. Each visitor gets a separate HTTP session. Changes survive a refresh and expire with the session or server restart. There are no user accounts or permanent storage. Use fictional data only.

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
