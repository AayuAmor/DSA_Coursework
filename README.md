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
- `ArrayBlockingQueue` for bounded producer-consumer transport

## Current Status

### Phase 1: Static GUI Foundation

Phase 1 implemented the static application shell and professional monochromatic dashboard GUI.

### Phase 2: Stock Data Foundation

Phase 2 introduced the immutable `StockQuote` model, the testable `StockPriceGenerator` service, and real quote table formatting support.

### Phase 3: Producer and Bounded Queue

Phase 3 introduced `QuoteQueueManager`, `StockDataProducer`, continuous quote production, dynamic producer delay, and safe producer lifecycle controls.

### Phase 4: Consumer Thread and EDT-Safe Updates

Phase 4 completed the basic producer-consumer pipeline. The consumer removes quotes with `queue.take()`, stores them in `HistoricalDataStore`, and the controller updates Swing components safely on the EDT.

### Phase 5: SMA and EMA Algorithm Foundation

Phase 5 adds synchronous financial indicator calculation for algorithm verification:

```text
Calculate button
    ↓
Swing EDT validates input
    ↓
HistoricalDataStore snapshot
    ↓
IndicatorEngine
    ↓
SMA and EMA
    ↓
IndicatorResult
    ↓
IndicatorResultPanel
```

Implemented Phase 5 behaviour:

- `HistoricalDataStore` supplies defensive price snapshots.
- `IndicatorEngine` is stateless, thread-safe and independent of Swing.
- SMA uses a sliding window and runs in O(n).
- EMA uses a single-pass recursive formula and runs in O(n).
- Output lists stay aligned with input prices using `Double.NaN` before the first complete period.
- `IndicatorResult` stores immutable calculation output with validation and latest-value helpers.
- The result summary panel displays real latest price, SMA, EMA and calculation time.
- Input validation rejects invalid periods and insufficient historical prices.

Phase 5 limitation: indicator calculation still runs synchronously on the Swing EDT. This is temporary for algorithm verification.

## Queue vs Historical Storage

Queue:

- Temporary transport between producer and consumer
- Bounded with `ArrayBlockingQueue`
- Items are removed by the consumer using `take()`
- Prevents uncontrolled memory growth and provides backpressure

HistoricalDataStore:

- Retained stock quote history after consumption
- Thread-safe storage grouped by symbol
- Returns defensive snapshots
- Intended as future input for SMA and EMA calculations
- Uses a per-symbol retention limit to avoid unlimited in-memory growth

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
- Indicator settings card with synchronous Phase 5 calculation trigger
- Indicator result summary panel showing calculated values
- Live market quote table updated by consumed queue data
- Static custom-rendered chart preview
- Feed statistics display with queue usage updates
- Mutable status bar for application, producer, consumer and queue states
- Model classes:
  - `StockQuote`
  - `IndicatorResult`
  - `AppStatus`
- Service classes:
  - `StockPriceGenerator`
  - `HistoricalDataStore`
  - `IndicatorEngine`
- Concurrency classes:
  - `QuoteQueueManager`
  - `StockDataProducer`
  - `StockDataConsumer`
  - `ProducerListener`
  - `ConsumerListener`
- Utility classes for constants, component styling, and input parsing

## Deliberately Excluded from Phase 5

The following are not implemented in this phase:

- `ExecutorService`
- Indicator worker threads
- `SwingWorker`
- `Future`
- Cancellation
- Gradual progress updates
- Configurable thread-pool behaviour
- Real chart data
- Live SMA/EMA chart overlays
- Thread monitor dialog
- Database logic
- Network stock API integration

## Planned Next Phase

Phase 6 will move indicator calculation off the EDT and introduce:

- `ExecutorService`
- Configurable indicator worker pool
- Background calculation
- Safe result return to the EDT
- Progress updates
- Cancellation

These behaviours are planned only and are not complete in the current phase.
