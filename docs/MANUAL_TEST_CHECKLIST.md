# Manual Test Checklist

Fill in Actual Result, Pass/Fail and Evidence Screenshot after manual execution.

| Test ID | Feature | Steps | Expected Result | Actual Result | Pass/Fail | Evidence Screenshot |
|---|---|---|---|---|---|---|
| GUI-01 | Initial interface | Launch with `mvn exec:java`. | Dashboard opens; status is Idle; Start enabled; Stop and Cancel disabled; chart empty state visible. |  |  |  |
| FEED-01 | Start feed | Click Start Feed. | Producer and consumer start; quotes appear in table; status becomes Feed Active. |  |  |  |
| FEED-02 | Stop feed | Click Stop Feed while feed is running. | Producer and consumer stop cleanly; Start re-enabled; Stop disabled. |  |  |  |
| FEED-03 | Change speed | Move speed slider while feed is running. | Delay label updates; quote production speed changes without freezing GUI. |  |  |  |
| QUEUE-01 | Bounded capacity | Run feed and observe queue statistics. | Queue usage never exceeds configured capacity. |  |  |  |
| CON-01 | Consumer display | Start feed and observe table. | Consumed quotes appear with formatted time, symbol, price and change. |  |  |  |
| IND-01 | Valid calculation | Collect enough history, enter valid period and workers, click Calculate. | Background calculation completes; result panel and chart update. |  |  |  |
| IND-02 | Insufficient history | Enter period larger than available symbol history. | Warning explains required and available prices; no task starts. |  |  |  |
| IND-03 | Invalid period | Enter blank/text/decimal/out-of-range window size. | Field is highlighted; natural-language validation message is shown. |  |  |  |
| IND-04 | Invalid worker count | Enter blank/text/0/9 in Worker Threads. | Field is highlighted; calculation is not submitted. |  |  |  |
| IND-05 | Cancel calculation | Start calculation and click Cancel while active. | Future cancellation is requested; controls restore; no cancelled result replaces prior chart. |  |  |  |
| CHART-01 | Dynamic result | Complete valid indicator calculation. | Chart shows real Price, SMA and EMA lines, dynamic scaling and latest-price marker. |  |  |  |
| MON-01 | Open monitor | Select View → Thread Monitor. | Non-modal monitor opens with five runtime rows and statistics. |  |  |  |
| MON-02 | Auto refresh | Keep monitor open while starting/stopping feed. | Table/statistics update automatically; manual Refresh also works. |  |  |  |
| SHUT-01 | Close while idle | Launch and close without starting feed. | Window closes cleanly; no errors. |  |  |  |
| SHUT-02 | Close while running | Start feed, then close window. | Controls disable; producer/consumer terminate; frame disposes. |  |  |  |
| SHUT-03 | Close during calculation | Start calculation, then close window. | Active calculation is cancelled; executor shuts down; monitor closes if open. |  |  |  |
