# MarketStream

MarketStream is a Java Swing desktop application foundation for a university Data Structures, Algorithms and Multithreading coursework project. The final application is intended to become a real-time financial market dashboard, developed incrementally across coursework phases.

## Technology Stack

- Java 17+
- Java Swing
- Maven
- FlatLaf
- MVC-inspired package separation
- Custom Swing rendering for the static chart preview
- JUnit 5 for unit testing
- `ArrayBlockingQueue` for bounded producer backpressure

## Current Status

### Phase 1: Static GUI Foundation

Phase 1 implemented the static application shell and professional monochromatic dashboard GUI. The interface provides the main dashboard layout, controls, quote table, static chart preview, result cards, feed statistics, and status bar.

### Phase 2: Stock Data Foundation

Phase 2 introduced the immutable `StockQuote` model, the testable `StockPriceGenerator` service, and a synchronous quote-table display pipeline used to verify generated quote data.

### Phase 3: Producer and Bounded Queue

Phase 3 introduces the first multithreaded component: a dedicated producer thread and a bounded thread-safe quote queue.

Current Phase 3 workflow:

```text
Start Feed
    ↓
Producer Thread
    ↓
StockPriceGenerator
    ↓
StockQuote
    ↓
ArrayBlockingQueue
```

Implemented Phase 3 behaviour:

- **Start Feed** launches one dedicated `MarketStream-Producer` thread.
- `StockDataProducer` continuously creates `StockQuote` objects.
- `QuoteQueueManager` wraps an `ArrayBlockingQueue<StockQuote>`.
- Queue capacity is bounded to prevent uncontrolled memory growth.
- `queue.put()` creates backpressure when the queue is full.
- The speed slider safely changes the producer delay without restarting the producer.
- Producer callbacks are marshalled to the Swing Event Dispatch Thread before updating GUI state.
- **Stop Feed** uses cooperative shutdown and thread interruption.
- The queue may fill to `100 / 100` because there is intentionally no consumer yet.
- The quote table remains empty in Phase 3 because queued quotes are not consumed until Phase 4.

## How to Run

```bash
mvn clean package
mvn exec:java
```

If the Maven Exec Plugin is not configured in your environment, launch the compiled main class from your IDE:

```text
com.marketstream.Main
```

## Implemented Components

- Main application entry point with FlatLaf setup
- `DashboardFrame` main window
- Header panel with application branding and static system-ready status
- Data feed controls card with Start/Stop lifecycle controls
- Indicator settings card
- Live market quote table, intentionally empty during Phase 3
- Static custom-rendered price and indicator chart preview
- Indicator result summary boxes
- Feed statistics display with queue usage updates
- Mutable status bar for application, producer, consumer and queue states
- Model classes:
  - `StockQuote`
  - `IndicatorResult`
  - `AppStatus`
- Service class:
  - `StockPriceGenerator`
- Concurrency classes:
  - `QuoteQueueManager`
  - `StockDataProducer`
  - `ProducerListener`
- Utility classes for constants, component styling, and basic input parsing

## Deliberately Excluded from Phase 3

The following are not implemented in this phase:

- Consumer thread
- `queue.take()` processing loop
- Quote-table updates from queued data
- Historical data storage
- SMA and EMA algorithms
- Indicator thread pool
- `SwingWorker`
- Dynamic graph data
- Complete input validation behaviour
- Thread monitor
- Database logic
- Network stock API integration

## Planned Next Phase

Phase 4 will implement:

- Consumer thread
- `queue.take()` usage
- Historical storage
- Safe quote-table updates through the Swing Event Dispatch Thread

These behaviours are planned only and are not complete in the current phase.
