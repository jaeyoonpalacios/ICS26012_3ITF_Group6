# ICS26012 Operating Systems - Group 6 Scheduling Simulator

## Requirements

- Java 17 or newer with desktop/Swing support.
- No third-party libraries; the project uses only the Java standard library.

## Run the executable JAR

    java -jar Group6_Scheduler.jar

## Source layout

```text
src/
  app/      Main.java, AppFrame.java, AlgorithmModule.java
  fcfs/     FcfsModule.java, FcfsScheduler.java, FcfsResult.java, FcfsProcess.java,
            FcfsGanttSlice.java, FcfsGanttRecorder.java, FcfsPanel.java, FcfsTest.java
  sjf/      SjfModule.java, SjfScheduler.java, SjfResult.java, SjfProcess.java,
            SjfGanttSlice.java, SjfGanttRecorder.java, SjfPanel.java, SjfTest.java
  sstf/     SstfModule.java, SstfScheduler.java, SstfResult.java, SstfStep.java,
            SstfPanel.java, SstfTest.java
  clook/    ClookModule.java, ClookScheduler.java, ClookResult.java, ClookStep.java,
            ClookPanel.java, ClookTest.java
  META-INF/services/app.AlgorithmModule
```

Each algorithm package owns its scheduler, result/process/step/Gantt data, Swing panel,
input validation, graph drawing, sample data, and executable test. The app discovers
modules through `app.AlgorithmModule`; module packages do not import or inherit from
each other. Some support/UI code is intentionally duplicated to keep the modules
self-contained.

## Compile and package on Windows (PowerShell)

Run these commands from the `SourceCode` project directory:

```powershell
$sources = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force .\build\classes | Out-Null
javac --release 17 -d .\build\classes $sources
New-Item -ItemType Directory -Force .\build\classes\META-INF\services | Out-Null
Copy-Item .\src\META-INF\services\app.AlgorithmModule .\build\classes\META-INF\services\app.AlgorithmModule
jar --create --file Group6_Scheduler.jar --main-class app.Main -C .\build\classes .
```

On Linux/macOS, compile the Java files with `javac --release 17 -d build/classes
$(find src -name '*.java')`, copy `src/META-INF/services/app.AlgorithmModule` into
`build/classes/META-INF/services/`, then package with
`jar --create --file Group6_Scheduler.jar --main-class app.Main -C build/classes .`.

The resulting JAR has `app.Main` as its entry point and includes the four service
providers.

## Run module tests

After compilation, run each module's standalone expected-versus-actual tests:

    java -cp .\build\classes fcfs.FcfsTest
    java -cp .\build\classes sjf.SjfTest
    java -cp .\build\classes sstf.SstfTest
    java -cp .\build\classes clook.ClookTest

Or run them from the packaged JAR by replacing `.\build\classes` with
`Group6_Scheduler.jar`.

Tests cover reference outputs, CPU idle periods/ties/single-process cases, disk
duplicates, head-boundary and request-at-head cases, seek paths, movement totals,
and average seek distance.

## Algorithms and conventions

- FCFS (CPU, non-preemptive): Calanoc, Maryrose Meagan.
- SJF (CPU, non-preemptive): Veracruz, Patricia Marie.
- SSTF (disk): Dela Cruz, Jerome Antonio.
- C-LOOK (disk): Escaner, Alessandra Loraine.
- CPU time starts at 0; idle time is shown; context-switch cost is 0.
- CPU ties use earlier arrival, then lower PID. Turnaround = completion - arrival;
  waiting = turnaround - burst; response = first CPU time - arrival.
- CPU utilization = busy time / total time x 100; throughput = process count / total time.
- Disk cylinders are 0 to N-1 (default N=200); disk size is 1-10000 and requests are
  limited to 1-100. Head movement is the sum of absolute differences.
- SSTF breaks equal-distance ties toward the lower cylinder and removes requests
  individually, preserving duplicates.
- C-LOOK follows the selected direction and jumps to the furthest pending request on
  the other side; the wrap jump is counted in movement and shown in the path.
- Average seek distance = total head movement / request count.

The Load Sample Data buttons retain the existing sample values. Replace them with the
facilitator's practice sets when those are provided.
