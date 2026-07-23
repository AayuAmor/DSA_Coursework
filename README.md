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
- `ExecutorService` for background indicator calculations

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

Phase 5 added stateless SMA/EMA calculations, immutable `IndicatorResult` output, validation, and a synchronous result display for algorithm verification.

### Phase 6: Background Indicator Thread Pool

Phase 6 moves indicator calculation off the Swing EDT and into a configurable background worker pool:

```text
Calculate button
    ↓
Swing EDT validation
    ↓
Historical price snapshot
    ↓
ExecutorService
    ↓
Indicator Worker Thread
    ↓
IndicatorResult
    ↓
SwingUtilities.invokeLater
    ↓
Swing EDT result display
```

Cancellation workflow:

```text
Cancel button
    ↓
Future.cancel(true)
    ↓
Worker interruption
    ↓
EDT resets controls
```

Implemented Phase 6 behaviour:

- The EDT validates symbol, period and worker count.
- `HistoricalDataStore` supplies a defensive price snapshot before task submission.
- `IndicatorExecutorManager` owns a fixed-size `ThreadPoolExecutor`.
- `IndicatorTask` calculates SMA and EMA on a worker thread.
- Progress is reported in meaningful stages: 5%, 15%, 50%, 85%, 100%.
- Progress/result/cancel/error callbacks are marshalled back to the EDT.
- `Future.cancel(true)` enables cooperative cancellation.
- One active GUI indicator calculation is allowed at a time.
- Worker-count input configures the pool size from 1 to 8 workers.
- The worker pool supports future concurrent indicator tasks, but a single SMA/EMA calculation remains sequential.
- Window close cancels active indicator work and shuts down indicator workers.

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
- Intended as input for SMA and EMA calculations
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
- Indicator settings card with worker-count configuration and cancellation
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
  - `IndicatorExecutorManager`
  - `IndicatorTask`
  - `IndicatorTaskListener`
- Utility classes for constants, component styling, and input parsing

## Deliberately Excluded from Phase 6

The following are not implemented in this phase:

- Dynamic chart data
- Live price chart updates
- SMA chart overlay
- EMA chart overlay
- Thread monitor dialog
- Database logic
- External stock API
- Graph export
- Report generation

The chart still uses preview data. Dynamic Price, SMA and EMA chart integration belongs to a later phase.
