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

## Current Status

### Phase 1: Static GUI Foundation

Phase 1 implemented the static application shell and professional monochromatic dashboard GUI. The interface provides the main dashboard layout, controls, quote table, static chart preview, result cards, feed statistics, and status bar.

### Phase 2: Stock Data Foundation

Phase 2 introduces a synchronous, testable stock-data pipeline without multithreading:

1. The user clicks **Generate Test Quote**.
2. `DashboardController` handles the button action on the Swing Event Dispatch Thread.
3. `StockPriceGenerator` creates one simulated `StockQuote`.
4. `QuoteTablePanel` displays the quote.
5. `FeedStatisticsPanel` increments the received quote count.
6. `StatusBarPanel` reports the generated quote while the application remains Idle.

`StockQuote` now represents one immutable market update with validated timestamp, symbol, latest price, and previous price. It derives price and percentage changes from those values.

`StockPriceGenerator` simulates small market movements for AAPL, GOOG, and MSFT. It maintains the latest price for each supported symbol and accepts an injectable `Random` instance for deterministic unit tests.

The quote table now starts empty and accepts real `StockQuote` objects. The temporary **Generate Test Quote** button verifies the Phase 2 pipeline and is expected to be removed or replaced when Phase 3 introduces a producer thread.

All Phase 2 actions still run synchronously on the Swing Event Dispatch Thread. No producer-consumer threading exists yet.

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
- Data feed controls card with a temporary Phase 2 test quote button
- Indicator settings card
- Live market quote table backed by `StockQuote` display methods
- Static custom-rendered price and indicator chart preview
- Indicator result summary boxes
- Feed statistics display with update methods
- Status bar
- Model classes:
  - `StockQuote`
  - `IndicatorResult`
  - `AppStatus`
- Service class:
  - `StockPriceGenerator`
- Utility classes for constants, component styling, and basic input parsing
- Empty concurrency package reserved for later phases

## Deliberately Excluded from Phase 2

The following are not implemented in this phase:

- Producer or consumer threads
- `ArrayBlockingQueue` feed processing
- `ExecutorService`
- Continuous quote generation
- `Thread.sleep()` or timers for fake live feeds
- `SwingWorker` calculations
- Live chart updates
- Historical data storage
- SMA and EMA algorithms
- Database logic
- Graceful shutdown handling
- Thread monitoring
- Complete validation behaviour

## Planned Next Phase

Phase 3 will introduce the producer-consumer foundation, including:

- `ArrayBlockingQueue`
- Producer thread
- Continuous quote generation
- Dynamic speed control

These behaviours are planned only and are not complete in the current phase.
