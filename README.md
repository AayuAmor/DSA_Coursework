# MarketStream

MarketStream is a Java Swing desktop application foundation for a university Data Structures, Algorithms and Multithreading coursework project. The final application is intended to become a real-time financial market dashboard, developed incrementally across coursework phases.

## Technology Stack

- Java 17+
- Java Swing
- Maven
- FlatLaf
- MVC-inspired package separation
- Custom Swing chart rendering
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

Phase 4 completed the producer-consumer pipeline. The consumer removes quotes with `queue.take()`, stores them in `HistoricalDataStore`, and the controller updates Swing components safely on the EDT.

### Phase 5: SMA and EMA Algorithm Foundation

Phase 5 added stateless SMA/EMA calculations, immutable `IndicatorResult` output, validation, and result display.

### Phase 6: Background Indicator Thread Pool

Phase 6 moved indicator calculation off the Swing EDT and into a configurable worker pool with staged progress and cancellation.

### Phase 7: Dynamic Price and Indicator Chart

Phase 7 replaces static preview chart values with real calculated data from `IndicatorResult`:

```text
Indicator Worker Thread
    ↓
IndicatorResult
    ↓
SwingUtilities.invokeLater
    ↓
Swing EDT
    ↓
StockChartPanel.displayResult
    ↓
repaint
    ↓
paintComponent
```

Implemented Phase 7 behaviour:

- Static preview arrays were removed from `StockChartPanel`.
- The chart receives real Price, SMA and EMA values from `IndicatorResult`.
- Only the latest 60 aligned values are displayed.
- Dynamic Y-axis scaling includes all finite visible Price, SMA and EMA values.
- `Double.NaN` indicator values are skipped and never drawn as zero.
- SMA/EMA line paths are segmented across unavailable values.
- The latest price is shown with a red marker and label.
- The graph surface remains white.
- Result delivery and repaint happen on the Swing EDT.
- Indicator calculations remain on background indicator worker threads.

Chart update timing:

- The chart refreshes after an explicit indicator calculation completes.
- It does not recalculate continuously for every new quote.
- Newer feed data appears after the next calculation.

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
- Data feed controls with Start/Stop lifecycle controls
- Indicator settings with worker-count configuration and cancellation
- Indicator result summary panel
- Dynamic custom Price/SMA/EMA chart
- Live market quote table updated by consumed queue data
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
  - `IndicatorExecutorManager`
  - `IndicatorTask`
- Chart helper:
  - `ChartDataMapper`

## Deliberately Excluded from Phase 7

The following are not implemented in this phase:

- Continuous automatic indicator recalculation
- Live price-only chart updates
- Thread monitor dialog
- Database logic
- External stock API
- Chart image export
- CSV export
- PDF report generation
- Multiple chart tabs
- Candlestick charts
- Zoom and pan framework
- External chart dependency

## Planned Next Phase

A later phase may focus on:

- Complete validation and error polish
- Application/thread monitor
- Advanced status monitoring
- Final testing and documentation

These behaviours are planned only and are not complete in the current phase.
