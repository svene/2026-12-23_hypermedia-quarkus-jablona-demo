# Findings: from Hono on GraalVM to Jablona

Original: `2026-03-15_hypermedia-quarkus-graalvm-hono-demo` at `f23d547`, Quarkus 3.32.4.
Port: Jablona 0.1.0-SNAPSHOT at `ef4b005`, then named jhtml, Quarkus 3.40.2.1, Java 25.

This is the report of the port. The app has since moved to the released Jablona 0.1.0, see
[After the port](#after-the-port).

**The port sends the same bytes as the original.** The markup moved over unchanged; only the `${…}` had to be
rewritten. One escaping rule got in the way, in three places, and one `raw` solved it. I found no wrong output from Jablona.

## Before and after

| | Before | After |
|---|---|---|
| Lines of code, without tests | 1585 | 1075 |
| – templates (before: with routes, entry point, watcher) | 410 TypeScript | 261 Jablona |
| – JS engine, pool, live reload | 285 | 23 |
| – other Java | 563 | 563 |
| – `pom.xml` | 245 | 162 |
| – config, SQL, own JS | 82 | 66 |
| Clean build | 10.3 s (10.0–10.5) | 5.9 s (5.8–6.0) |
| Packaged app | 93 MB, 169 jars | 30 MB, 142 jars |

- Lines are not blank and include comments; vendored libraries, lock files, Dockerfiles, Maven wrapper and docs are left out.
- Build: four runs each, one at a time, Temurin 25, dependencies already downloaded, `-DskipTests` (neither has Java tests).
  Before is `mvn process-classes`, `npm run build`, `mvn package`, without `npm ci`. After is `mvn package`.
- The two run different Quarkus versions, so not all of the difference has to come from the templates.

## What was awkward in Jablona

- **A class around every template.** `final class X { static Html render(…) { return html`…`; } }` where TypeScript has
  one exported function.
- **`Html` is not a response.** Quarkus does not know the type, so each resource method ends in `.value()` and returns a
  `String`. A `MessageBodyWriter<Html>` in `jablona-quarkus` would fix that. *Fixed in 0.1.0.*
- **Template errors in dev mode name two files.** The browser shows a Java compile error in
  `target/generated-sources/…/PersonTable.java`. The real message, with the `.jablona` name and line, is inside it.
- **Automatic browser reload is up to the application.** Quarkus looks for changes only when a request comes in. The
  original pushed an event when its bundle changed; here `dev.js` asks `/dev-reload` every second. A change showed after
  about 3 s. A template error shows by itself, too, but after the repair Quarkus's error page needs a manual reload.

Better than before: `javac` checks templates, view models, routes and event names in the normal build. In the original
only the editor did, as esbuild strips types without checking them. The generated TypeScript, the Groovy script in the
`pom.xml`, the JSON between Java and JS and the pool of JS contexts are gone.

## What the escaping rules blocked

**Text in hyperscript**, in three places:

```html
_="on click halt the event then send ${PersonEventName.PersonDetailsRow_CloseCmd}(id:${vm.id()})"
```

`_` takes only numbers and booleans, so the event name does not compile. The error is javac's
`no suitable method found for js(…)`, which does not say what to do. `PersonEventName.hyperscript()` returns
`Html.raw(name())`. This is the only `raw` in the app, and it is safe because a name is a Java identifier. A way to pass
an enum constant or an identifier as code would avoid it. *0.1.0 has `identifier(…)` for this.*

Everything else passed without changes:

- Event names in `hx-trigger="${name}[detail.id == ${id}] from:body"`: allowed outside the filter, and the id is a number.
- Whole URLs in `hx-get`, `hx-put` and `hx-delete`: they start with `/`.
- Alpine's `$store`, the `data:` icon and the inline script, as they hold no values.

## Bugs

In Jablona: none found.

In the original, kept in the port unless noted, and fixed here since (see [After the port](#after-the-port)):

- **Enter in the edit form discards the changes.** "< Back" is the first submit button of the form, so Enter presses it.
- **Search** is case-sensitive, and it also finds street names although the field says "firstname or lastname".
- **An unknown or missing `id` gives a 500**, not a 404 or 400. So does a `PUT` without all fields.
- **`/dev-reload` is a 404 outside dev mode**, an error in the console of every page load.
- **A clean checkout does not build** with the documented order, `npm run build` first: esbuild needs
  `web-api-consts.ts`, which Maven generates. Gone in the port.

## After the port

On 2026-12-23 the app moved to Jablona 0.1.0: new names for the packages, artifacts and files (`.jablona`), resource
methods that return `Html`, and `identifier(…)` instead of `PersonEventName.hyperscript()`. No `raw` is left.
1537 requests to the app before and after gave the same status, headers and body (for the twelve 500s: status only),
and all 13 Playwright tests pass. The table above was not measured again.

Later that day the four bugs above that the port had kept were fixed, so **the app no longer sends the same bytes as the
original**:

- Enter in the edit form saves.
- Search ignores case and looks only at first and last names.
- An unknown `id` gives a 404, also for a `PUT`, which had answered 200. A missing `id` or form field gives a 400.
- The page loads `dev.js` only in dev mode.

Four new Playwright tests cover them. The unused files that the port had left were deleted: `QuarkusProfile`, `PageVM`,
`UserVM`, `templates/home.html`, the htmx extension `path-params.js` and the old htmx, hyperscript and Alpine versions.

## How it was checked

This is about the port, before the changes above.

- **Responses**: 1550 requests to both apps gave the same status, headers and body (for the seven 500s: status only).
  They cover every fragment for all 150 people, searches, saves with markup, quotes, umlauts and emoji, and deletes.
- **Browser**: Chromium did the same 21 steps in both: open, dark mode off and on, search, no match, clear, expand one and two
  rows, collapse, edit, back, save, Enter, reload, bulk delete, delete with nothing checked. DOM, input values, requests
  and console were the same each time. In three screenshots a few pixels in one corner differed by at most 2 of 255;
  that varies between loads of the same app.
- **Playwright**: all 13 tests pass on both; `main.spec.ts` is unchanged.
- **Not checked**: the Docker images and a native build.

## What else changed

- `JTSPersonRouteName`, `JTSPersonEventName` and `HonoWebApiSharedConsts` are now `PersonRouteName`, `PersonEventName` and
  `WebApiConsts`, as there is no TypeScript side any more. Their values are the same.
- `/js/dev.js` and what `/dev-reload` sends in dev mode, see above.
- Java 21 became 25, also in the Dockerfiles, because Jablona needs it.
- The Playwright tests still need Node and TypeScript. Rewriting them in Java would have meant different tests.
- Not taken over: `architecture.md`, `development.md`, `VARIANT-COMPARISON.md` and the IntelliJ run configurations.
- Left as they were at first, though unused: `QuarkusProfile`, `PageVM`, `UserVM`, `templates/home.html`, old htmx,
  hyperscript and Alpine versions.
