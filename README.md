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

Phase 4 completes the basic producer-consumer data pipeline:

```text
Producer Thread
    ↓
ArrayBlockingQueue
    ↓
Consumer Thread
    ↓
HistoricalDataStore
    ↓
SwingUtilities.invokeLater()
    ↓
Swing EDT
    ↓
JTable
```

Implemented Phase 4 behaviour:

- **Start Feed** starts the consumer first, then the producer.
- Producer creates `StockQuote` objects and places them into the bounded queue.
- Consumer waits with blocking `queue.take()` and removes quotes one at a time.
- Consumer stores each quote in `HistoricalDataStore`.
- Consumer never modifies Swing directly.
- `DashboardController` marshals consumer callbacks to the Swing Event Dispatch Thread with `SwingUtilities.invokeLater()`.
- The Swing EDT updates `QuoteTablePanel`, queue statistics, and status labels.
- The queue now drains continuously instead of permanently filling to capacity.
- The speed slider still changes producer delay safely while running.
- **Stop Feed** interrupts both producer and consumer for cooperative shutdown.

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
- Indicator settings card
- Live market quote table updated by consumed queue data
- Static custom-rendered price and indicator chart preview
- Indicator result summary boxes
- Feed statistics display with queue usage updates
- Mutable status bar for application, producer, consumer and queue states
- Model classes:
  - `StockQuote`
  - `IndicatorResult`
  - `AppStatus`
- Service classes:
  - `StockPriceGenerator`
  - `HistoricalDataStore`
- Concurrency classes:
  - `QuoteQueueManager`
  - `StockDataProducer`
  - `StockDataConsumer`
  - `ProducerListener`
  - `ConsumerListener`
- Utility classes for constants, component styling, and basic input parsing

## Deliberately Excluded from Phase 4

The following are not implemented in this phase:

- SMA algorithm
- EMA algorithm
- Indicator engine
- Indicator `ExecutorService`
- Configurable calculation thread pool
- Progress calculations
- Live indicator graph overlay
- Complete input validation behaviour
- Thread monitor dialog
- Database logic
- Network stock API integration

## Planned Next Phase

The next phase will implement the indicator engine foundation, including:

- SMA calculations
- EMA calculations
- Safe use of historical snapshots as indicator input

These behaviours are planned only and are not complete in the current phase.
