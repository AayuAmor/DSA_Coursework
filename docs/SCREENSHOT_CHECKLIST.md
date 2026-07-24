# Screenshot Checklist

Capture real screenshots from the running application. Do not fabricate screenshots.

| # | Screenshot | State to Create | Must Be Visible | Suggested Figure Title | Supports Report Section |
|---|---|---|---|---|---|
| 1 | Initial dashboard | Launch with `mvn exec:java` | Idle status, Start enabled, Stop/Cancel disabled, empty chart state | Initial MarketStream Dashboard | GUI overview |
| 2 | Feed running | Click Start Feed and wait for rows | Quote table updating, feed active status | Live Producer-Consumer Feed | Producer and consumer design |
| 3 | Queue and feed statistics | Feed running | Queue usage, pressure label, quote count | Queue Usage and Feed Statistics | Queue/backpressure |
| 4 | Indicator validation error | Enter invalid period such as `abc` and calculate | Highlighted field and natural-language warning | Indicator Input Validation | Validation/error handling |
| 5 | Background calculation in progress | Use valid input after collecting history | Progress bar, Calculate disabled, Cancel enabled | Background Indicator Calculation | Executor and EDT safety |
| 6 | Completed SMA/EMA result | Let calculation complete | Latest price, SMA, EMA, calculation time | Indicator Result Summary | Algorithm output |
| 7 | Dynamic chart | Completed calculation | Price, SMA, EMA lines and latest marker | Dynamic Price and Indicator Chart | Chart rendering |
| 8 | Thread monitor while feed active | View → Thread Monitor during feed | Producer/consumer active states and queue values | Thread Monitor During Feed | Monitoring |
| 9 | Thread monitor while calculation active | Open monitor during calculation | Indicator executor active worker count | Thread Monitor During Calculation | Executor monitoring |
| 10 | Queue-pressure warning | If reproducible, run with consumer pressure/full queue | Elevated or High pressure label | Queue Pressure Indicator | Backpressure |
| 11 | Graceful stopped state | Click Stop Feed | Stopped state and safe stop message | Graceful Feed Stop | Lifecycle |
| 12 | Test results terminal | Run `mvn clean test` | Build success and test totals | Automated Test Results | Verification evidence |
| 13 | Package output terminal | Run `mvn clean package` | JAR path and build success | Release Build Output | Release verification |
