# Scatter and Gather Mentorship Example / CompletableFuture

A simple Java 8 and Spring Boot course assignment demonstrating the **Scatter-Gather** design pattern using **CompletableFuture**.

## Example: Flight search

A traveler searches for flights from Cairo, Egypt, to Riyadh, Saudi Arabia. The application searches three simulated airlines asynchronously, gathers their offers, and returns them sorted from cheapest to most expensive in Egyptian pounds (LE / EGP).

| Airline | Sample price (LE) |
| --- | ---: |
| EgyptAir | 8,000 |
| Saudia | 10,000 |
| Flynas | 6,000 |

All data is hardcoded for learning purposes. No database or external airline API is required.

## What is Scatter-Gather?

- **Scatter:** Send independent tasks to multiple providers asynchronously so they can run concurrently.
- **Gather:** Wait for the tasks and combine their results into one response.
- **Sort:** Order the aggregated flight offers by price.

```mermaid
flowchart TD
    A["GET /flights: Cairo to Riyadh"] --> B["Scatter"]
    B --> C["EgyptAir: 8,000 LE"]
    B --> D["Saudia: 10,000 LE"]
    B --> E["Flynas: 6,000 LE"]
    C --> F["Gather all results"]
    D --> F
    E --> F
    F --> G["Sort by price (ascending)"]
    G --> H["Flynas, EgyptAir, Saudia"]
```

If each independent search took two seconds, sequential searches would take about six seconds. Concurrent searches could finish in about two seconds with enough threads. This is an illustrative comparison; the hardcoded methods in this example return immediately.

## What is CompletableFuture?

`CompletableFuture<T>` represents the eventual result of an asynchronous operation. Here, `T` is a `Flight` object.

| Method | Purpose |
| --- | --- |
| `supplyAsync()` | Starts an asynchronous task that returns a result. |
| `allOf()` | Returns a future that completes when all supplied futures complete. |
| `join()` | Waits for completion if necessary and retrieves a result (or throws an unchecked exception on failure). |

### Example

```java
// Scatter
CompletableFuture<Flight> f1 =
        CompletableFuture.supplyAsync(() -> egyptAir());

CompletableFuture<Flight> f2 =
        CompletableFuture.supplyAsync(() -> saudia());

CompletableFuture<Flight> f3 =
        CompletableFuture.supplyAsync(() -> flynas());

// Wait for all tasks
CompletableFuture.allOf(f1, f2, f3).join();

// Gather
List<Flight> flights = Arrays.asList(
        f1.join(), f2.join(), f3.join()
);

// Sort by cheapest price
flights.sort(Comparator.comparingInt(Flight::getPrice));

return flights;
```

All three tasks are submitted before waiting. `allOf()` does not collect their values, so each future is joined to retrieve its result.

## Run the application

Requirements: Java 8, Maven 3.5+ and Spring Boot 2.7.18.

From the project root:

```bash
mvn spring-boot:run
```

Open in a browser or Postman:

```http
GET http://localhost:8080/flights
```

### Expected response

```json
[
  {
    "airline": "Flynas",
    "price": 6000
  },
  {
    "airline": "EgyptAir",
    "price": 8000
  },
  {
    "airline": "Saudia",
    "price": 10000
  }
]
```

All prices are in LE.

## Project structure

```text
src/main/java/com/example/flights/
├── FlightApplication.java
├── controller/FlightController.java
├── model/Flight.java
└── service/FlightService.java
```

## Learning notes

The default executor used by `supplyAsync()` is typically the common ForkJoinPool. The controller waits for all three results before returning. A real booking application would need an appropriate executor for blocking API calls, timeouts, error handling, availability checks and a supported Spring Boot version. Spring Boot 2.7.18 is used here solely for Java 8 compatibility.
