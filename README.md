# Globitel Telecom Operations (GTO) Platform

> A Java billing engine built during my internship at **Globitel**, simulating real-world Call Detail Record (CDR) ingestion, polymorphic cost calculation, multi-threaded log processing, and fault-tolerant error handling.

---

## Background

During my internship at **Globitel**, the engineering team assigned this project as a structured Java refresher exercise. The goal was to rebuild core Java fundamentals while simultaneously learning new concepts I hadn't worked with before — including the **Streams API**, **lambda expressions**, and **concurrent programming** with threads and atomic operations.

The platform is modelled on a real telecom billing context: it ingests raw CDR log entries (voice calls and data sessions), validates and parses them, calculates the cost per record using configurable tariff rates, aggregates usage per subscriber, and produces a final bill — all while handling malformed records gracefully and processing data across multiple threads concurrently.

---

## Features

- **Multi-threaded CDR ingestion** — raw log entries are split across worker threads for parallel processing
- **Polymorphic billing engine** — voice and data records each implement their own cost formula behind a shared interface
- **Fault-tolerant parsing** — malformed records are caught, logged to `data/error.log`, and skipped without interrupting the pipeline
- **Subscriber aggregation** — usage records are grouped per caller and totalled into a final bill
- **Stream analytics** — post-processing statistics computed using the Java Streams API and lambda expressions
- **Thread-safe shared state** — concurrent collections and atomic operations ensure correctness under parallel execution

---

## Concepts Demonstrated

| Concept | Implementation |
|---|---|
| **Interfaces** | `Billable` — enforces a billing contract across all record types |
| **Abstract Classes & Inheritance** | `CallDetailRecord` as a shared base; `VoiceCallRecord` and `DataSessionRecord` as concrete subtypes |
| **Polymorphism** | `calculateCost()` dispatched at runtime to the correct subtype |
| **Singleton Pattern** | `TariffConfiguration` — a single global source of billing rates |
| **Rich Enums** | `CallStatus` — type-safe constants carrying metadata and a factory method |
| **Generics & Collections** | `ArrayList`, `HashSet`, `HashMap`, and their concurrent equivalents |
| **Lambda Expressions** | Used throughout Stream pipelines for filtering, mapping, and aggregation |
| **Streams API** | Filter, map, reduce, collect, and optional chaining with `ifPresent()` |
| **Method References** | `CallDetailRecord::getDuration`, `Subscriber::new` |
| **Concurrency** | `Runnable`, `Thread`, `start()`, `join()` |
| **Thread-Safe Collections** | `ConcurrentHashMap`, `ConcurrentLinkedQueue` |
| **Atomic Operations** | `AtomicInteger.incrementAndGet()` for race-free counters |
| **Synchronization** | `synchronized` methods on `Subscriber` to protect `ArrayList` writes |
| **Exception Handling** | Multi-catch, try-with-resources, checked vs. unchecked exceptions |
| **File I/O** | `BufferedWriter` / `FileWriter` for persistent error logging |

---

## Architecture

```
gto-platform/
└── src/com/globitel/
    ├── billing/
    │   ├── BillingEngine.java        ← Entry point & orchestrator
    │   └── LogProcessor.java         ← Runnable worker — processes one log chunk
    ├── core/
    │   ├── CallStatus.java           ← Rich enum: SUCCESS, FAILED, DROPPED
    │   └── TariffConfiguration.java  ← Singleton: billing rates configuration
    └── model/
        ├── Billable.java             ← Interface: calculateCost() contract
        ├── CallDetailRecord.java     ← Abstract base: shared CDR fields
        ├── VoiceCallRecord.java      ← Concrete: per-minute voice billing
        ├── DataSessionRecord.java    ← Concrete: per-MB data billing
        └── Subscriber.java           ← Account aggregator: usage history + bill
```

### Data Flow

```
rawLogs[]  ──► splitIntoChunks() ──► Worker-1 ─┐
                                    Worker-2 ─┤──► ConcurrentHashMap<Subscriber>
                                    Worker-3 ─┘    ConcurrentLinkedQueue<CDR>
                                                    AtomicInteger (success count)
                                         │
                                    join() — main thread waits
                                         │
                              ┌──────────▼──────────────┐
                              │  Subscriber billing      │  calculateTotalBill()
                              │  Stream analytics        │  filter → mapToInt → sum
                              │  Error log flush         │  BufferedWriter
                              └─────────────────────────┘
```

### Billing Rates

| Service | Rate |
|---|---|
| Voice Call | $0.05 / minute (partial minutes rounded up) |
| Data Session | $0.02 / MB (simulated at 2 MB/sec) |

---

## Getting Started

### Prerequisites

| Requirement | Version |
|---|---|
| Java JDK | 17+ (project uses OpenJDK 23.0.2) |
| VS Code | Any recent version |
| Java Extension Pack | Required for VS Code support |

### Compiling

From the project root in PowerShell:

```powershell
$javac = "$env:USERPROFILE\.jdks\openjdk-23.0.2\bin\javac.exe"
$files = Get-ChildItem src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
& $javac -d bin $files
```

### Running

```powershell
$java = "$env:USERPROFILE\.jdks\openjdk-23.0.2\bin\java.exe"
& $java -cp bin com.globitel.billing.BillingEngine
```

### Expected Output

```
=== Globitel Billing Engine ===

Launching 3 worker threads...

  [Worker-1] started — 3 record(s) assigned.
  [Worker-2] started — 3 record(s) assigned.
  [Worker-3] started — 1 record(s) assigned.
  [Worker-2] Malformed record — queued for error log: CDR-00X,...
  [Worker-2] Malformed record — queued for error log: CDR-00Y,...
  [Worker-3] finished.
  [Worker-2] finished.
  [Worker-1] finished.

All workers finished. Writing errors and computing bills...

=== Billing complete. 7 total records submitted. ===

--- Subscriber: 0799001001 ---
  Records : 2
  Due     : $1.95

--- Subscriber: 0799003003 ---
  Records : 2
  Due     : $12.40

--- Subscriber: 0799007007 ---
  Records : 1
  Due     : $0.00

=== Stream Analytics ===
Successful records        : 3
Total duration (SUCCESS)  : 480 seconds
Successful call IDs       : [CDR-001, DAT-001, DAT-002]
Average duration (SUCCESS): 160.0 seconds

=== System Statistics ===
Total Successful Calls   : 3
Total Revenue Generated  : $14.35
```

Malformed records are appended to `data/error.log` on each run. To reset it:

```powershell
Clear-Content data/error.log
```

---

## Key Design Decisions

| Decision | Rationale |
|---|---|
| `implements Runnable` over `extends Thread` | Preserves the single inheritance slot; cleanly separates task logic from thread execution |
| Eager Singleton for `TariffConfiguration` | JVM class-loading is inherently thread-safe — eliminates the race condition of lazy null-check initialisation |
| `computeIfAbsent()` for subscriber creation | A single atomic operation on `ConcurrentHashMap`, replacing the non-atomic check-then-act pattern |
| `synchronized` on `Subscriber` methods | Multiple threads may reference the same `Subscriber` instance; `ArrayList` is not thread-safe under concurrent writes |
| Error queue flushed post-`join()` | `BufferedWriter` is not thread-safe; deferring all file I/O to the main thread after workers finish removes the need for synchronisation on I/O |
| `Math.ceil(duration / 60.0)` | Telecom billing convention: partial minutes are charged as full minutes. The `60.0` literal is critical — integer division would silently discard the remainder |
