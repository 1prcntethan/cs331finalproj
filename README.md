# Calisthenics Log

## Compile and run

Use the course JDK 25. Extract the ZIP and open a terminal in the folder containing
Server.java and index.html. Gson 2.11.0 is included. To run just the app, skip to the app commands below.
For the full build with tests, download JUnit Platform Console Standalone 1.11.4
once into this folder. The submission ZIP already includes junit.jar.

On macOS or Linux

```sh
curl -fL https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar -o junit.jar
```

On Windows PowerShell

```powershell
curl.exe -fL https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar -o junit.jar
```

### App only

Compile with `javac -cp gson.jar Entry.java WorkoutLog.java Server.java` and run
`java -cp .:gson.jar Server` (Windows uses `java -cp ".;gson.jar" Server`).

### Full build

On macOS or Linux run

```sh
javac -cp gson.jar:junit.jar Entry.java WorkoutLog.java Server.java WorkoutLogTest.java ServerTest.java
java -cp .:gson.jar Server
```

On Windows PowerShell run

```powershell
javac -cp "gson.jar;junit.jar" Entry.java WorkoutLog.java Server.java WorkoutLogTest.java ServerTest.java
java -cp ".;gson.jar" Server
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

After compiling, run this command on macOS or Linux

```sh
java -Dworkoutlog.slowchecks=true -jar junit.jar execute -cp .:gson.jar --scan-class-path
```

On Windows PowerShell run

```powershell
java "-Dworkoutlog.slowchecks=true" -jar junit.jar execute -cp ".;gson.jar" --scan-class-path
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
