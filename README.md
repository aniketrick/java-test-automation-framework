![Tests](https://github.com/aniketrick/java-test-automation-framework/actions/workflows/tests.yml/badge.svg)

**Latest test report:** https://aniketrick.github.io/java-test-automation-framework/

# Java Test Automation Framework

Automated tests in Java for the [Restful Booker](https://restful-booker.herokuapp.com) practice API, run on every push with GitHub Actions. I'm building this up step by step: API tests first, then Selenium UI tests, then performance and accessibility checks.

## What's tested so far

| Test class | What it checks |
|---|---|
| `HealthCheckTest` | The API is up |
| `GetBookingsTest` | Listing bookings returns 200 and JSON |
| `CreateBookingTest` | A new booking is saved with exactly the details sent |
| `BookingLifecycleTest` | Log in, update and delete a booking, and confirm an update without a token is refused (403) |
| `LoginTest` (UI) | Valid login shows products, locked-out user sees an error, adding an item updates the cart |
| `AccessibilityTest` (UI) | Login and products pages pass axe-core checks for WCAG 2.2 AA, and the test confirms axe actually ran checks so it can't pass on a blank page |

## Performance test (k6)

`performance/booking-load-test.js` ramps up to 5 virtual users for 40 seconds. Each user lists bookings, then reads one real booking picked at random from that list.

| Measure | Threshold | Latest local result |
|---|---|---|
| Failed requests | under 1% | 0% (0 of 244) |
| 95th percentile response time | under 2 seconds | 200 ms |
| Median response time | none | 139 ms |

The load is kept small on purpose, because Restful Booker is a shared public practice API.

**Lesson learned:** my first run failed with 11% errors. The API was healthy, but the test read a fixed booking (ID 1) that other people kept deleting, so k6 counted the 404s as failures. Picking real IDs from the live list fixed it and made the test more realistic.

Run it with `k6 run performance/booking-load-test.js`.

## How it's built

- **Java 21, JUnit 5, REST Assured, Maven**
- **`BaseApiTest`** holds shared settings (base URL and headers) so each test stays short
- **Each test logs in and creates its own booking** in `@BeforeEach`, so tests don't depend on each other
- **The base URL can be changed without touching code:** `mvn test -DbaseUrl=https://other-environment`
- **GitHub Actions** runs the suite on every push and pull request, and uploads the test reports even when tests fail
- **Selenium with page objects** (`LoginPage`, `InventoryPage`) and explicit waits. Chrome's password pop-ups are switched off so they can't block clicks

## Run it locally

```bash
mvn test
```

