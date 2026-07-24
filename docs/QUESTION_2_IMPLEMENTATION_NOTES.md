# Question 2 Implementation Notes

These notes summarize the implemented MarketStream design using actual class and method names. They are source material for the coursework report, not a replacement for the final report.

## GUI Design

`DashboardFrame` builds a professional Swing dashboard using black, white and grey styling from `UIConstants`. The main sections are:

- `FeedControlPanel` for Start/Stop and speed control.
- `IndicatorSettingsPanel` for symbol, period, worker count, Calculate, Cancel and progress.
- `QuoteTablePanel` for consumed stock quotes.
- `StockChartPanel` for dynamic Price/SMA/EMA rendering.
- `IndicatorResultPanel` for summary values.
- `StatusBarPanel` for application and concurrency state.
- `ThreadMonitorDialog` for runtime monitoring.

## Producer-Consumer Design

`StockDataProducer` runs on a dedicated `MarketStream-Producer` thread. It calls `StockPriceGenerator.generateRandomQuote()` and inserts quotes into `QuoteQueueManager` with `put()`.

`QuoteQueueManager` wraps an `ArrayBlockingQueue`, which provides fixed capacity and blocking backpressure. When the queue is full, the producer waits rather than dropping quotes or growing memory usage.

`StockDataConsumer` runs on `MarketStream-Consumer`. It removes quotes using `take()`, stores them in `HistoricalDataStore`, and notifies the controller.

## Queue and Backpressure

The queue capacity is configured by `UIConstants.QUEUE_CAPACITY`. `FeedStatisticsPanel.determineQueuePressure()` classifies usage:

- 0-69%: Normal
- 70-89%: Elevated
- 90-100%: High pressure

Producer blocking is normal backpressure, not an error.

## Historical Snapshot Pattern

`HistoricalDataStore` uses `ReentrantReadWriteLock` to coordinate concurrent access. It stores quotes by supported symbol and enforces `UIConstants.MAX_HISTORICAL_QUOTES_PER_SYMBOL`.

Important methods:

- `addQuote(StockQuote)`
- `getQuoteSnapshot(String)`
- `getPriceSnapshot(String)`
- `getTotalQuoteCount()`

Snapshots are defensive and unmodifiable, so indicator calculations use a stable copy while the feed continues.

## SMA Pseudocode

Implemented in `IndicatorEngine.calculateSma(List<Double>, int)`.

```text
validate prices and period
runningSum = 0
for each price index i:
    runningSum += price[i]
    if i >= period:
        runningSum -= price[i - period]
    if i < period - 1:
        result.add(NaN)
    else:
        result.add(runningSum / period)
```

Complexity:

- Time: O(n)
- Auxiliary calculation space: O(1), excluding result list

## EMA Pseudocode

Implemented in `IndicatorEngine.calculateEma(List<Double>, int)`.

```text
validate prices and period
multiplier = 2.0 / (period + 1.0)
for indexes before first complete period:
    result.add(NaN)
firstEma = SMA of first complete period
result.add(firstEma)
previousEma = firstEma
for each remaining price:
    currentEma = price * multiplier + previousEma * (1 - multiplier)
    result.add(currentEma)
    previousEma = currentEma
```

Complexity:

- Time: O(n)
- Auxiliary calculation space: O(1), excluding result list

## Indicator Thread Pool

`IndicatorExecutorManager` owns a fixed-size `ThreadPoolExecutor`. Worker threads are named `MarketStream-Indicator-1`, `MarketStream-Indicator-2`, etc.

The worker-count field configures pool capacity for concurrent indicator tasks. A single SMA/EMA calculation remains sequential; the UI does not claim one calculation uses every worker.

`IndicatorTask` implements `Callable<IndicatorResult>` and reports staged progress through `IndicatorTaskListener`.

## EDT Safety

Producer, consumer and indicator workers do not mutate Swing components. `DashboardController` receives background callbacks and uses `SwingUtilities.invokeLater()` before updating view classes.

Examples:

- Producer callbacks update status/queue panels through EDT scheduling.
- Consumer callbacks update `QuoteTablePanel.addQuote()` on the EDT.
- Indicator callbacks update progress, result panel and chart on the EDT.

## Cancellation

`DashboardController.handleCancelCalculation()` calls `Future.cancel(true)`. `IndicatorTask` checks `Thread.currentThread().isInterrupted()` between stages and throws `CancellationException` cooperatively.

Cancelled tasks notify `onTaskCancelled()` and do not deliver successful results.

## Synchronization Strategy

- `ArrayBlockingQueue` coordinates producer and consumer transfer.
- `AtomicBoolean` controls producer and consumer running state.
- `AtomicInteger` stores producer delay.
- `ReentrantReadWriteLock` protects historical storage.
- `Future.cancel(true)` and interrupt checks support indicator cancellation.
- Controller calculation IDs protect against stale callbacks.

## Graceful Shutdown

`DashboardController.handleWindowClosing()`:

1. Marks status as `SHUTTING_DOWN`.
2. Disables feed and indicator controls.
3. Disposes the thread monitor dialog.
4. Stops producer and consumer.
5. Cancels active indicator task.
6. Uses `MarketStream-Shutdown` helper thread for bounded termination waits.
7. Shuts down `IndicatorExecutorManager`.
8. Disposes the frame on the EDT.

No production code uses `Thread.stop()`.

## Input Validation and Error Handling

`InputValidator` parses and validates numeric input ranges. `IndicatorSettingsPanel` gives visual feedback with subtle red field styling and tooltips.

`ErrorMessageMapper` converts expected exceptions into safe natural-language GUI messages.

## Chart Rendering

`StockChartPanel` displays real `IndicatorResult` data. `ChartDataMapper` handles aligned trimming to the latest `UIConstants.MAX_CHART_POINTS`, dynamic range calculation, coordinate mapping and NaN-safe series handling.

The chart updates only after explicit indicator calculation so prices, SMA and EMA remain aligned to the same snapshot.

## Test Evidence References

- Algorithm correctness: `IndicatorEngineTest`
- Producer/consumer lifecycle: `StockDataProducerTest`, `StockDataConsumerTest`
- Pipeline and stress: `ProducerConsumerPipelineTest`, `ProducerConsumerStressTest`
- Historical concurrency: `HistoricalDataStoreTest`
- Indicator executor/cancellation: `IndicatorExecutorManagerTest`, `IndicatorTaskTest`
- Chart logic: `ChartDataMapperTest`, `StockChartPanelTest`
- Monitoring: `ThreadMonitorSnapshotTest`, `ThreadMonitorDialogTest`
