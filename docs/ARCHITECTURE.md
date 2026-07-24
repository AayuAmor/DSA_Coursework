# MarketStream Architecture

## Main Runtime Architecture

```mermaid
flowchart TD
    EDT[Swing EDT]
    Controller[DashboardController]
    Producer[MarketStream-Producer]
    Consumer[MarketStream-Consumer]
    Queue[ArrayBlockingQueue via QuoteQueueManager]
    History[HistoricalDataStore]
    Executor[IndicatorExecutorManager]
    Task[IndicatorTask]
    Monitor[ThreadMonitorDialog]

    EDT --> Controller
    Controller --> Producer
    Controller --> Consumer
    Producer --> Queue
    Queue --> Consumer
    Consumer --> History
    Controller --> Executor
    Executor --> Task
    Controller --> Monitor
```

## Quote Flow

```mermaid
flowchart TD
    Generator[StockPriceGenerator]
    Producer[Producer Thread]
    Queue[ArrayBlockingQueue]
    Consumer[Consumer Thread]
    History[HistoricalDataStore]
    EDT[Swing EDT]
    Table[JTable in QuoteTablePanel]

    Generator --> Producer
    Producer --> Queue
    Queue --> Consumer
    Consumer --> History
    Consumer --> EDT
    EDT --> Table
```

## Indicator Flow

```mermaid
flowchart TD
    Button[Calculate button]
    EDT[Swing EDT validation]
    Snapshot[Historical price snapshot]
    Executor[ExecutorService]
    Task[IndicatorTask]
    Engine[IndicatorEngine]
    Result[IndicatorResult]
    EDTResult[Swing EDT result delivery]
    Panels[IndicatorResultPanel and StockChartPanel]

    Button --> EDT
    EDT --> Snapshot
    EDT --> Executor
    Executor --> Task
    Task --> Engine
    Engine --> Result
    Result --> EDTResult
    EDTResult --> Panels
```

## Shutdown Flow

```mermaid
flowchart TD
    Close[Window close]
    Controller[DashboardController shutdown]
    Disable[Disable controls]
    ProducerStop[Producer stop]
    ConsumerStop[Consumer stop]
    CancelTask[Cancel indicator task]
    ExecutorStop[Indicator executor shutdown]
    MonitorStop[Monitor timer stop]
    Waiter[MarketStream-Shutdown helper]
    Dispose[Dispose window on EDT]

    Close --> Controller
    Controller --> Disable
    Controller --> MonitorStop
    Controller --> ProducerStop
    Controller --> ConsumerStop
    Controller --> CancelTask
    Controller --> Waiter
    Waiter --> ExecutorStop
    Waiter --> Dispose
```

## Package Responsibilities

- `com.marketstream.model`: immutable domain and monitoring models.
- `com.marketstream.service`: stock quote generation, historical storage and indicator algorithms.
- `com.marketstream.concurrency`: producer, consumer, bounded queue, indicator tasks and executor management.
- `com.marketstream.controller`: lifecycle coordination and EDT-safe delivery.
- `com.marketstream.view`: Swing frame and dialogs.
- `com.marketstream.view.components`: reusable dashboard panels.
- `com.marketstream.view.chart`: Swing-independent chart mapping helpers.
- `com.marketstream.util`: UI constants, validation and safe error-message mapping.

## Thread Responsibilities

| Thread | Responsibility | Swing Access |
|---|---|---|
| Swing EDT | Event handling, component updates, painting, monitor timer events | Yes |
| `MarketStream-Producer` | Generate quotes and enqueue them | No |
| `MarketStream-Consumer` | Dequeue quotes and store history | No |
| `MarketStream-Indicator-*` | Calculate SMA/EMA in `IndicatorTask` | No |
| `MarketStream-Shutdown` | Bounded service termination waits | No direct Swing mutation; disposes via EDT |
