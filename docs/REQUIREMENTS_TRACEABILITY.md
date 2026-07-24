# MarketStream Requirement Traceability Matrix

This matrix maps the Question 2 coursework requirements to concrete MarketStream implementation evidence and automated tests.

| Requirement Area | Requirement | Implementation Evidence | Test Evidence | Status |
|---|---|---|---|---|
| GUI | Main window | `DashboardFrame` composes feed controls, indicator controls, quote table, chart, result panel and status bar. | Swing smoke coverage in `StockChartPanelTest`, `ThreadMonitorDialogTest`, integration chart tests. | COMPLETE |
| GUI | Start Data Feed | `DashboardController.handleStartFeed()` starts `StockDataConsumer` then `StockDataProducer`; `FeedControlPanel.setFeedRunning(true)` updates buttons. | `StockDataProducerTest`, `ProducerConsumerPipelineTest`, `ProducerConsumerStressTest`. | COMPLETE |
| GUI | Stop Data Feed | `DashboardController.handleStopFeed()` requests cooperative stop and restores feed controls. | `StockDataProducerTest.stopTerminatesProducer`, `StockDataConsumerTest.stopTerminatesConsumerBlockedOnTake`. | COMPLETE |
| GUI | Calculate Indicators | `DashboardController.handleCalculateIndicators()` validates input and submits `IndicatorTask` to `IndicatorExecutorManager`. | `IndicatorBackgroundPipelineTest`, `IndicatorTaskTest`. | COMPLETE |
| GUI | Speed slider | `FeedControlPanel` slider uses `UIConstants.MIN_FEED_DELAY_MS` to `MAX_FEED_DELAY_MS`; `DashboardController.handleDelayChanged()` updates producer delay. | `StockDataProducerTest.delayCanBeChangedSafely`. | COMPLETE |
| GUI | Live quote table | `QuoteTablePanel.addQuote()` appends consumed quotes and enforces `MAX_QUOTE_TABLE_ROWS`. | `ProducerConsumerPipelineTest`, `ProducerConsumerStressTest`. | COMPLETE |
| GUI | Status bar | `StatusBarPanel` displays application, producer, consumer, queue and message state; controller uses `updateApplicationStatus`. | Covered indirectly through controller flows and manual checklist. | COMPLETE |
| GUI | Indicator result display | `IndicatorResultPanel.displayResult(IndicatorResult)` displays latest price, SMA, EMA and calculation time. | `IndicatorChartPipelineTest` verifies result-to-chart pipeline; model tests verify values. | COMPLETE |
| GUI | Graphical chart | `StockChartPanel.displayResult()` renders real price/SMA/EMA data with `ChartDataMapper`. | `ChartDataMapperTest`, `StockChartPanelTest`, `IndicatorChartPipelineTest`. | COMPLETE |
| Producer | Dedicated background producer | `StockDataProducer` runs on thread named `MarketStream-Producer`. | `StockDataProducerTest.startProducesAtLeastOneQuote`. | COMPLETE |
| Producer | Random hypothetical symbols | `StockPriceGenerator` generates quotes for supported symbols AAPL, GOOG and MSFT. | `StockPriceGeneratorTest`. | COMPLETE |
| Producer | Adjustable delay | `StockDataProducer.setDelayMillis()` uses clamped delay from UI slider. | `StockDataProducerTest.delayCanBeChangedSafely`. | COMPLETE |
| Producer | No GUI blocking | Producer callbacks are marshalled by `DashboardController` with `SwingUtilities.invokeLater`. | Code audit; producer tests run without Swing. | COMPLETE |
| Queue | Bounded thread-safe queue | `QuoteQueueManager` wraps `ArrayBlockingQueue`. | `QuoteQueueManagerTest`. | COMPLETE |
| Queue | Fixed capacity | `QuoteQueueManager.capacity()` returns constructor capacity; UI uses `UIConstants.QUEUE_CAPACITY`. | `QuoteQueueManagerTest`, queue pressure tests. | COMPLETE |
| Queue | Backpressure | `QuoteQueueManager.put()` blocks when full; producer waiting callback reports pressure. | `StockDataProducerTest.producerRespectsQueueCapacity`, `producerCanBeInterruptedWhileBlockedOnPut`. | COMPLETE |
| Queue | No uncontrolled memory growth | Queue capacity is fixed; table/history/chart also have retention limits. | `QuoteQueueManagerTest`, `HistoricalDataStoreTest.retentionLimitIsEnforced`. | COMPLETE |
| Consumer | Queue removal | `StockDataConsumer.run()` calls `QuoteQueueManager.take()`. | `StockDataConsumerTest.consumerTakesQueuedQuoteAndStoresIt`. | COMPLETE |
| Consumer | Safe quote processing | Consumer stores quotes in `HistoricalDataStore` and reports callbacks. | `StockDataConsumerTest`, `ProducerConsumerPipelineTest`. | COMPLETE |
| Consumer | No direct Swing updates | Consumer has no Swing imports; controller marshals callbacks to EDT. | Code audit. | COMPLETE |
| GUI Thread | EDT-only component updates | Controller uses `SwingUtilities.invokeLater`; `QuoteTablePanel.addQuote()` asserts EDT. | Code audit and Swing tests. | COMPLETE |
| Historical Data | Separate retained history | `HistoricalDataStore` stores consumed quotes independently of the queue. | `HistoricalDataStoreTest`. | COMPLETE |
| Historical Data | Concurrent access safety | `HistoricalDataStore` uses `ReentrantReadWriteLock`. | `HistoricalDataStoreTest.concurrentReadersAndWritersKeepSnapshotsSafeAndRetentionBounded`. | COMPLETE |
| Historical Data | Defensive snapshots | `getQuoteSnapshot()` and `getPriceSnapshot()` return unmodifiable defensive snapshots. | `HistoricalDataStoreTest.returnedSnapshotIsDefensive`. | COMPLETE |
| Indicators | SMA | `IndicatorEngine.calculateSma()` uses an O(n) sliding window. | `IndicatorEngineTest`. | COMPLETE |
| Indicators | EMA | `IndicatorEngine.calculateEma()` uses one-pass recursive EMA initialization from SMA. | `IndicatorEngineTest`. | COMPLETE |
| Indicators | Background execution | `IndicatorExecutorManager` fixed pool executes `IndicatorTask`. | `IndicatorExecutorManagerTest`, `IndicatorBackgroundPipelineTest`. | COMPLETE |
| Indicators | Observable progress | `IndicatorTask` reports monotonic staged progress 5, 15, 50, 85, 100. | `IndicatorTaskTest.successfulTaskReturnsCorrectResultAndCallbacks`. | COMPLETE |
| Indicators | Safe result return | `IndicatorTask` returns immutable `IndicatorResult`; controller delivers result on EDT. | `IndicatorTaskTest`, `IndicatorResultTest`. | COMPLETE |
| Synchronization | Producer-consumer safety | `ArrayBlockingQueue` coordinates producer and consumer. | `ProducerConsumerStressTest`. | COMPLETE |
| Synchronization | No race-condition corruption | Queue and history are thread-safe; snapshot tests stress concurrent access. | `ProducerConsumerStressTest`, `HistoricalDataStoreTest`. | COMPLETE |
| Synchronization | Clean cancellation | `Future.cancel(true)` interrupts `IndicatorTask`, which cooperatively throws `CancellationException`. | `IndicatorTaskTest.cancellationDuringStagedWorkExitsCleanly`. | COMPLETE |
| Shutdown | Stop Feed shutdown | Controller calls producer/consumer stop and awaits termination in helper path. | Producer/consumer lifecycle tests. | COMPLETE |
| Shutdown | Window-close shutdown | `DashboardController.handleWindowClosing()` disables controls, stops services, cancels calculation and shuts executor on helper thread. | Manual verification checklist; unit tests cover service pieces. | COMPLETE |
| Shutdown | No `Thread.stop()` | No production code uses `Thread.stop()`. | Code audit. | COMPLETE |
| Shutdown | No abandoned executor threads | `IndicatorExecutorManager.shutdown()` / `shutdownNow()` and tests clean up executors. | `IndicatorExecutorManagerTest`. | COMPLETE |
| Bonus | Error handling | `ErrorMessageMapper` and validation helpers produce safe user messages. | `InputValidatorTest`, controller audit. | COMPLETE |
| Bonus | Progress bar | `IndicatorSettingsPanel.setProgress()` displays staged progress. | `IndicatorTaskTest`; manual checklist. | COMPLETE |
| Bonus | Chart | `StockChartPanel` dynamically renders prices, SMA and EMA. | `ChartDataMapperTest`, `StockChartPanelTest`. | COMPLETE |
| Bonus | Configurable worker pool | `IndicatorExecutorManager.configurePoolSize()` validates and reconfigures fixed pool. | `IndicatorExecutorManagerTest`. | COMPLETE |
| Bonus | Thread monitoring | `ThreadMonitorDialog` displays immutable `ThreadMonitorSnapshot` data. | `ThreadMonitorDialogTest`, `ThreadMonitorSnapshotTest`. | COMPLETE |
