# Calisthenics Log

## Compile and run

Use the course JDK 25. Open a terminal in the folder containing Server.java
and index.html. The app uses only the JDK and a web browser. On Windows,
macOS and Linux, run

```sh
javac Entry.java WorkoutLog.java Server.java
java Server
```

Open http://127.0.0.1:8080/ in a browser. The log stays in memory across page
refreshes. Press Ctrl+C in the terminal to stop the server and clear the log.

## Walkthrough

1. Choose a date, enter Pull-ups, set Sets to 3 and Reps to 8, leave Seconds at 0 and click Add.
2. Add an L-sit with 12 seconds and zero sets and reps. Both rows appear in insertion order.
3. Click Edit beside Pull-ups. Change Reps to 9 and click Save. The row keeps its position.
   Edit again and use Cancel to discard changes.
4. Click Delete beside the L-sit to remove it immediately.

Blank numeric fields count as zero. Use nonnegative whole numbers. Sets and reps
must both be positive or both zero. Supply a hold, sets with reps, or both.
Invalid edits leave the previous workout intact.

## Changes since the proposal

Editing replaced search and summary statistics. GET /entries lists every entry.
POST /add takes date (YYYY-MM-DD), exercise, sets, reps and seconds as query
parameters and returns the new ID. POST /edit takes the same fields plus id
and returns an edited flag. POST /delete takes id and returns a removed flag.
A missing workout returns false. Editing replaces an immutable Entry at the
same index with the same ID. The log returns a copy of its list.

## Tests

JUnit is only needed for tests. The submission ZIP includes junit.jar.
If you downloaded the code from GitHub, get JUnit Platform Console Standalone
1.11.4 first. On Windows use curl.exe instead of curl.

```sh
curl -fL https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar -o junit.jar
```

Compile and run the tests on Windows, macOS or Linux

```sh
javac -cp junit.jar Entry.java WorkoutLog.java Server.java WorkoutLogTest.java ServerTest.java
java "-Dworkoutlog.slowchecks=true" -jar junit.jar execute -cp . --scan-class-path
```

WorkoutLogTest exercises validation, snapshots, ID uniqueness, and editing and
removing with zero, one and multiple loop iterations. ServerTest starts a fresh
local server per test and checks the page, request parsing, JSON, and rejected
requests. Slow checks examine every entry after mutations. The tests use valid
representations and do not deliberately corrupt private fields.

## AI assistance

I used OpenAI ChatGPT (Codex) to review my proposal and existing Entry and
WorkoutLog classes, revise the ADTs, implement the HTTP server and HTML/JavaScript
interface, write and run JUnit tests, check the browser workflow, and prepare
this README and ZIP.
