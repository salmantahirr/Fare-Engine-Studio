# A fare engine for connecting rides

Can a fare calculator charge for a new journey exactly on the hour while protecting a rider from charges above a daily cap?

## Reproduce

Use OpenJDK 21 with source launcher.  Run python release.py with Python 3.12 to stage the source in a disposable folder and verify both stage and promoted outputs. Deployment is local only.

Run from the project directory with assertions enabled.

`java Fare.java`

## Design

A Java record represents one tap using an integer service minute and a zone count. One to three zones cost 180, 240 or 300 fictional minor units. The cap is 700. Traverse strictly increasing taps in one pass. Anchor the free transfer window on a charged journey. A transfer inside that hour never resets the clock.

Use an immutable list for each scenario. Reject duplicate or descending minutes, a zone of zero and minute 1440. Validate even after the cap has been reached.

## Evidence

A tap in minute 59 stays free after minute zero. Adding a two zone ride at minute 60 gives 420 in total. Three separated maximum fares stop at 700. Five valid examples return 0, 180, 420, 700 and 240. Four invalid sequences raise the expected exception. The test harness throws immediately on an unexpected result. See results.txt for captured output.

## Limits and next step

Use this engine for a single local day only. A production adapter must group by rider, resolve time zones and define duplicate tap policy before asking the calculator for a total.

[Reference](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/List.html)
