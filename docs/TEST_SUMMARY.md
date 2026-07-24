# Test Summary

## Testing Strategy

MarketStream uses JUnit 5 tests for model validation, service logic, producer-consumer concurrency, indicator executor behaviour, chart data mapping and lightweight Swing component smoke tests. Concurrency tests prefer `CountDownLatch`, bounded timeouts and explicit cleanup over unbounded sleeps.

## Unit-Test Categories

- Model validation: `StockQuoteTest`, `IndicatorResultTest`, `ThreadMonitorSnapshotTest`
- Utility validation: `InputValidatorTest`
- Algorithm verification: `IndicatorEngineTest`
- Chart mapping: `ChartDataMapperTest`
- Queue behaviour: `QuoteQueueManagerTest`

## Integration and Concurrency-Test Categories

- Producer lifecycle and backpressure: `StockDataProducerTest`
- Consumer lifecycle and waiting behaviour: `StockDataConsumerTest`
- Producer-consumer pipeline: `ProducerConsumerPipelineTest`
- Producer-consumer stress: `ProducerConsumerStressTest`
- Historical concurrent readers/writers: `HistoricalDataStoreTest.concurrentReadersAndWritersKeepSnapshotsSafeAndRetentionBounded`
- Indicator executor: `IndicatorExecutorManagerTest`
- Indicator background pipeline: `IndicatorBackgroundPipelineTest`
- Indicator task cancellation and progress: `IndicatorTaskTest`

## EDT and Swing Test Approach

Swing component tests use `SwingUtilities.invokeAndWait` where practical. Pixel-perfect rendering is avoided; tests verify state transitions and paint smoke behaviour using `BufferedImage`.

## Build Commands

```bash
mvn clean test
mvn clean package
mvn exec:java
```

## Latest Automated Test Results

Command executed twice:

```bash
mvn clean test
```

Latest observed result:

- Tests run: 108
- Failures: 0
- Errors: 0
- Skipped: 0
- Result: BUILD SUCCESS
- Latest execution time after final code fix: 6.126 s

## Latest Package Result

Command executed:

```bash
mvn clean package
```

- Result: BUILD SUCCESS
- Tests run during package: 108
- Failures: 0
- Errors: 0
- Skipped: 0
- Artifact: `target/marketstream-1.0.0-SNAPSHOT.jar`
- Package execution time after final code fix: 6.024 s

## Environmental Limitations

- GUI launch with `mvn exec:java` remains open until manually closed, so automated terminal runs should use a bounded timeout for smoke checking.
- Full usability and screenshot evidence must be captured manually on a graphical desktop session.
