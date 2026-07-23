# MarketStream

MarketStream is a Java Swing desktop application foundation for a university Data Structures, Algorithms and Multithreading coursework project. The final application is intended to become a real-time financial market dashboard, developed incrementally across coursework phases.

## Technology Stack

- Java 17+
- Java Swing
- Maven
- FlatLaf
- MVC-inspired package separation
- Custom Swing rendering for the static chart preview

## Current Status: Phase 1

Phase 1 implements the static application shell and professional monochromatic dashboard GUI only. The interface is intentionally prepared for later data structures, algorithms, and multithreading work without implementing those behaviours yet.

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
- Data feed controls card
- Indicator settings card
- Live market quotes table with removable preview data
- Static custom-rendered price and indicator chart preview
- Indicator result summary boxes
- Static feed statistics display
- Status bar
- Placeholder model classes:
  - `StockQuote`
  - `IndicatorResult`
  - `AppStatus`
- Utility classes for constants, component styling, and basic input parsing
- Empty service and concurrency packages reserved for later phases

## Deliberately Excluded from Phase 1

The following are not implemented in this phase:

- Producer or consumer threads
- `ArrayBlockingQueue` feed processing
- `ExecutorService`
- `SwingWorker` calculations
- Stock quote generation
- Live chart updates
- Historical data storage
- SMA and EMA algorithms
- Database logic
- Graceful shutdown handling
- Thread monitoring
- Complete validation behaviour

## Planned Next Phase

The next phase can introduce controlled data feed simulation and queue-based processing while keeping business logic outside the Swing component classes.
