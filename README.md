# hypermedia-quarkus-jablona-demo

The person app of [2026-03-15_hypermedia-quarkus-graalvm-hono-demo](https://github.com/svene/2026-03-15_hypermedia-quarkus-graalvm-hono-demo),
with its templates in [Jablona](https://github.com/svene/jablona) instead of TypeScript and Hono on GraalVM. Quarkus renders HTML, htmx and
hyperscript swap fragments, Alpine does dark mode. What the port taught: [FINDINGS.md](FINDINGS.md).

## Use

Needs Java 25.

| | |
|---|---|
| Dev mode | `mvn compile quarkus:dev`, then <http://localhost:8080> |
| Package and run | `mvn package && java -jar target/quarkus-app/quarkus-run.jar` |
| Browser tests | `cd playwright && npm ci && npx playwright install chromium && npm test` |

The browser tests are the original ones plus one for each bug fixed since, and the only thing here that needs Node. They
build the app and start it on port 8080, which must be free, with a freshly seeded in-memory database. Chromium has to be
installed only once.

## Where things are

In `src/main/java/dev/svenehrke/demo/inbound/web`:

- `*.jablona`: one template per component, next to the view models (`*Model.java`) they take.
- `PersonUIResource`: the component URLs, `/uiroute/{name}`; the names and URLs are in `PersonRouteName`.
- `PersonActionResource`: save (`PUT /person/{id}`) and bulk delete (`DELETE /delete`); the paths are in `WebApiConsts`.
- `PersonEventName`: the events that tie the rows together. After a save the server sends `PERSON_UPDATED` in
  `HX-Trigger`, and the open rows fetch themselves again.
- `infra/DevReloadSSE` with `js/dev.js`: in dev mode, the browser reloads by itself after a change.

## License

[Apache 2.0](LICENSE). The libraries under `src/main/resources/META-INF/resources` (htmx, hyperscript, Alpine, Bulma)
have their own licenses.
