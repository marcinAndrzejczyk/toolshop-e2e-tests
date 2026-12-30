# Toolshop E2E tests

[![E2E tests](https://github.com/marcinAndrzejczyk/toolshop-e2e-tests/actions/workflows/e2e.yml/badge.svg)](https://github.com/marcinAndrzejczyk/toolshop-e2e-tests/actions/workflows/e2e.yml)

This is a UI test suite I wrote for [Toolshop](https://practicesoftwaretesting.com),
a demo web shop made for practising test automation. I wanted a project that looks
like real work rather than a tutorial: a proper shop with login, a cart, a multi-step
checkout and several payment methods, tested end to end the way I would do it on a team.

It's written in **Java 21** with **Selenium 4** and **JUnit 6**. AssertJ for assertions,
REST Assured for setting up test data and Datafaker for generating users.

## What it tests

There are 33 tests covering what a customer actually does in the shop:

- browsing the catalog: search, filtering by category, sorting by name and price,
  what happens when nothing matches, and a product that's out of stock
- logging in, including a wrong password and an email that doesn't exist
- the cart: line totals, discounts and removing products
- the full checkout as a registered user, paid with each of the five payment methods,
  plus a check that the order shows up in the invoice history with the right total
- validation on the payment form: bank transfer, credit card and gift card,
  each with the exact error message the user should see

Tests are tagged `smoke` for the critical path and `regression` for the rest.

## How it's built

The tests use page objects, and each action returns the page you land on next,
so a test reads like the journey itself:

```java
cart.proceedToCheckout()
    .continueAsLoggedInUser()
    .fillIn(Address.warsaw())
    .proceedToPayment()
    .payWith(new CashOnDelivery())
    .confirmOrder();
```

A few things I cared about:

**No sleeps, no implicit waits.** Toolshop is an Angular app, so a lot happens
asynchronously. Instead of waiting a fixed time, the page objects wait for the page
to actually change, for example for the product list to differ from what it was
before sorting.

**Test data comes from the API, not from shared accounts.** Every test that needs
a user registers a fresh one through REST first. Wrong-password tests in particular
never touch the public demo account, because a few failed logins would lock it
for everyone.

**Each test gets its own browser.** A small JUnit extension starts the browser,
passes it into the test and closes it afterwards. When a test fails it takes a
screenshot first, which turned out to be the single most useful debugging tool
in this project.

**Payment methods are a sealed type.** Each method has different fields, so
`PaymentDetails` is a sealed interface with a record per method. The payment page
handles them in a `switch` without a `default` branch, so if a sixth method is ever
added, the code won't compile until it's handled.

## Things that went wrong along the way

Some of the most useful work here came from tests failing for reasons that had
nothing to do with my code.

**Products running out of stock.** Early tests used a hardcoded product. One day
everything in the cart and checkout failed at once: the demo is shared, other people
place orders too, and the product was out of stock. Now the tests ask the API for
products that are in stock at the moment they run.

**A discount I didn't know about.** Once products were picked at runtime, a cart test
started failing on the total. The randomly chosen product happened to be eco-friendly,
and those get a 5% discount. The test was wrong, not the app, so it now checks that
the total equals the subtotal minus discounts.

**A real bug.** The payment validation tests found that entering digits in the card
holder name shows an empty red error box: the form is blocked, but the user gets
no message. I reported it as [issue #1](https://github.com/marcinAndrzejczyk/toolshop-e2e-tests/issues/1).
The expected behaviour is kept as a disabled test, so it will come back once the app is fixed.

**CI couldn't reach the site.** Locally everything was green, on GitHub Actions
almost everything failed. The failure screenshots showed a Cloudflare
"verify you are human" page: the demo blocks browsers running on cloud servers.
Instead of fighting that, the pipeline now runs its own copy of Toolshop in Docker,
which is better anyway, because every run starts with a clean database.

**And then Docker didn't start.** One of Toolshop's images is built for a different
CPU architecture and crashes on GitHub's runners with `exec format error`.
I replaced that service with a stock nginx container and a small config
(`ci/docker-compose.ci.yml` and `ci/nginx.conf`), without changing anything in Toolshop itself.

## Running it

You need JDK 21 or newer and Chrome or Firefox. Maven comes with the wrapper.

```bash
./mvnw test                     # everything, against practicesoftwaretesting.com
./mvnw test -Dgroups=smoke      # just the critical path
./mvnw test -Dheadless=true     # without opening a browser window
./mvnw test -Dbrowser=firefox
```

Settings can be passed as a system property or an environment variable:

| Property | Environment variable | Default |
|---|---|---|
| `baseUrl` | `BASE_URL` | `https://practicesoftwaretesting.com` |
| `apiUrl` | `API_URL` | `https://api.practicesoftwaretesting.com` |
| `browser` | `BROWSER` | `chrome` |
| `headless` | `HEADLESS` | `false` |
| `timeout` | `TIMEOUT_SECONDS` | `10` |

Screenshots of failed tests end up in `target/screenshots/`.

## CI

GitHub Actions runs the suite on every push to `main`, on every pull request,
once a day and on demand. Each run starts Toolshop in Docker, seeds the database,
waits until the API and UI respond, runs the tests headless and publishes the results
in the Checks tab. Reports and failure screenshots are attached to the run.

## Where the code lives

| Package | What's inside |
|---|---|
| `api` | REST client used to set up test data |
| `config` | reading settings |
| `data` | test data and factories |
| `driver` | starting the browser |
| `extensions` | JUnit extension: browser per test, screenshots on failure |
| `pages` | page objects, checkout steps, shared components |
| `support` | small helpers |
| `tests` | the tests, grouped by feature |
