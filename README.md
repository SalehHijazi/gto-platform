# Globitel Telecom Operations (GTO) Platform

> A Java-based telecom billing engine built as a structured, 4-day learning platform. It simulates real-world Call Detail Record (CDR) ingestion, polymorphic cost calculation, and fault-tolerant error logging — demonstrating core Java OOP principles in a production-inspired context.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Core Concepts](#core-concepts)
3. [Code Breakdown](#code-breakdown)
4. [Getting Started](#getting-started)
5. [Project Roadmap](#project-roadmap)
6. [Directory Structure](#directory-structure)

---

## Project Overview

The **Globitel Telecom Operations Platform** is a billing engine that processes raw Call Detail Records (CDRs) from a telecom network. It parses log entries for two types of usage events — **Voice Calls** and **Data Sessions** — calculates the cost for each using configurable tariff rates, aggregates usage per subscriber, and generates a final bill.

The system is intentionally built to include real-world failure scenarios: malformed records (non-numeric durations, missing fields) are caught gracefully and written to a persistent `data/error.log` file rather than crashing the application.

**What it does, end-to-end:**

```
Raw log strings  →  Parse & Validate  →  CDR Objects (Voice / Data)
      ↓                                        ↓
 error.log  ←── Invalid records       Subscriber Aggregation
                                             ↓
                                     Cost Calculation (Polymorphism)
                                             ↓
                                     Final Bill printed to console
```

**Current billing rates:**

| Service Type | Rate                         |
|---|---|
| Voice Call   | $0.05 / minute (rounded up)  |
| Data Session | $0.02 / MB (simulated at 2 MB/sec) |

---

## Core Concepts

The codebase is designed as a deliberate showcase of fundamental Java engineering patterns. Each file demonstrates one or more named concepts.

### 1. Interface — Contract-Based Design

**File:** `src/com/globitel/model/Billable.java`

The `Billable` interface defines a single contract: any class that is billable **must** provide a `calculateCost()` implementation. This decouples the *what* (cost calculation exists) from the *how* (voice vs. data pricing logic), enabling the billing engine to operate on any `Billable` object without knowing its concrete type.

```java
public interface Billable {
    double calculateCost();
}
```

---

### 2. Abstract Class — Shared State, Deferred Behaviour

**File:** `src/com/globitel/model/CallDetailRecord.java`

`CallDetailRecord` (CDR) is an abstract class that implements `Billable`. It holds all shared fields common to every record type (`callId`, `callerNumber`, `duration`, `status`) with full encapsulation (private fields + getters/setters), but deliberately **does not** implement `calculateCost()`. This forces every concrete subclass to define its own pricing logic.

> **Key OOP principle:** Abstract classes are used when subclasses share state but diverge in behaviour.

---

### 3. Inheritance & Method Overriding — Polymorphism in Action

**Files:** `src/com/globitel/model/VoiceCallRecord.java`, `src/com/globitel/model/DataSessionRecord.java`

Both concrete classes extend `CallDetailRecord` and override `calculateCost()` with their own business logic:

- **`VoiceCallRecord`** — charges per minute (`Math.ceil` ensures partial minutes are rounded up).
- **`DataSessionRecord`** — simulates data consumption at 2 MB/sec and charges per megabyte.

Both classes call `super(...)` to reuse the parent constructor, and both apply the **same `status` guard** — only `SUCCESS` records incur a charge.

---

### 4. Singleton Pattern — Global Configuration

**File:** `src/com/globitel/core/TariffConfiguration.java`

`TariffConfiguration` is a classic **Singleton**: a class for which only one instance can ever exist in the JVM. The constructor is private, and access is exclusively through a static `getInstance()` method.

```java
public static TariffConfiguration getInstance() {
    if (instance == null) {
        instance = new TariffConfiguration();
    }
    return instance;
}
```

This guarantees that every part of the system reads billing rates from a single, consistent source — simulating how a real application would load rates from a configuration file or database once at startup.

---

### 5. Enum — Type-Safe Constants with Behaviour

**File:** `src/com/globitel/core/CallStatus.java`

Rather than using raw strings like `"SUCCESS"` scattered through the code, `CallStatus` is a rich enum that bundles a numeric status code and a human-readable description with each constant. It also provides a safe `fromString()` factory method for parsing log file strings with a `FAILED` default fallback.

---

### 6. Aggregation — HAS-A Relationship

**File:** `src/com/globitel/model/Subscriber.java`

`Subscriber` demonstrates **aggregation**: it *has a* collection of `CallDetailRecord` objects. The subscriber owns its call history and exposes a `calculateTotalBill()` method that iterates over all records and calls `calculateCost()` — leveraging **polymorphism** so the loop doesn't need to distinguish between voice and data records.

```java
public double calculateTotalBill() {
    double total = 0.0;
    for (CallDetailRecord cdr : callHistory) {
        total += cdr.calculateCost(); // Polymorphism!
    }
    return total;
}
```

---

### 7. Exception Handling & File I/O

**File:** `src/com/globitel/billing/BillingEngine.java`

The engine uses **try-with-resources** to safely open and automatically close a `BufferedWriter` to `data/error.log`. Inside the record-processing loop, a nested `try-catch` block catches:

- `NumberFormatException` — when the duration field cannot be parsed as an integer.
- `ArrayIndexOutOfBoundsException` — when a log entry has too few comma-separated fields.

Malformed records are written to `error.log` with the raw string and failure reason, while valid records continue to process normally.

---

## Code Breakdown

### Package Structure

```
src/
└── com/
    └── globitel/
        ├── billing/
        │   └── BillingEngine.java       ← Entry point (main method)
        ├── core/
        │   ├── CallStatus.java          ← Enum for call outcome types
        │   └── TariffConfiguration.java ← Singleton billing rates config
        └── model/
            ├── Billable.java            ← Interface: calculateCost()
            ├── CallDetailRecord.java    ← Abstract base class (CDR)
            ├── VoiceCallRecord.java     ← Concrete: voice billing logic
            ├── DataSessionRecord.java   ← Concrete: data billing logic
            └── Subscriber.java          ← Aggregates CDRs, produces a bill
```

---

### File-by-File Walkthrough

#### `BillingEngine.java` — The Orchestrator

This is the application entry point (`main` method). Its responsibilities:

1. **Defines** a hard-coded array of raw log strings that simulate incoming CDR data.
2. **Opens** `data/error.log` via try-with-resources for fault-tolerant writing.
3. **Iterates** over each raw log string with a `for` loop.
4. **Parses** each record by splitting on `,` and type-checking the `callId` prefix (`"DAT"` vs. `"CDR"`).
5. **Instantiates** either a `DataSessionRecord` or a `VoiceCallRecord` (both stored as `CallDetailRecord`).
6. **Filters** records belonging to the target subscriber (`0799001001`) and adds them to the `Subscriber` object.
7. **Catches** malformed records and appends them to `error.log`.
8. **Prints** the subscriber's final bill using `calculateTotalBill()`.

#### `CallDetailRecord.java` — The Domain Object

The backbone of the data model. Defines fields common to all call types:

| Field            | Type     | Description                                  |
|---|---|---|
| `callId`         | `String` | Unique record identifier                     |
| `callerNumber`   | `String` | Originating phone number                     |
| `receiverNumber` | `String` | Destination number or `INTERNET`             |
| `duration`       | `int`    | Duration in seconds                          |
| `status`         | `String` | Outcome: `SUCCESS`, `FAILED`, `DROPPED`      |

#### `VoiceCallRecord.java` — Voice Billing

- Extends `CallDetailRecord`.
- Overrides `calculateCost()`: converts seconds → minutes (ceiling), multiplies by `voiceRatePerMinute` from the `TariffConfiguration` singleton.
- Returns `0.0` for any non-`SUCCESS` record.

#### `DataSessionRecord.java` — Data Billing

- Extends `CallDetailRecord`.
- Overrides `calculateCost()`: simulates `duration * 2` MB downloaded, multiplies by `dataRatePerMb` from the `TariffConfiguration` singleton.
- Returns `0.0` for any non-`SUCCESS` record.

#### `TariffConfiguration.java` — Singleton Config

- Holds `voiceRatePerMinute = 0.05` and `dataRatePerMb = 0.02`.
- Private constructor + static `getInstance()` ensures a single global instance.
- In a production system, rates would be loaded from a database or config file inside the constructor.

#### `CallStatus.java` — Rich Enum

- Constants: `SUCCESS(1, "Call Connected Successfully")`, `FAILED(-1, "Call Failed to Connect")`, `DROPPED(0, "Call Dropped Mid-session")`.
- `fromString(String)` safely converts a raw log status string to an enum value, defaulting to `FAILED` on unknown input.

#### `Subscriber.java` — Aggregation Root

- Owns a `List<CallDetailRecord>` call history.
- `addRecord(CallDetailRecord)` appends any CDR subtype (polymorphism).
- `calculateTotalBill()` iterates the history and sums all costs.

---

### Data Flow Diagram

```
BillingEngine.main()
    │
    ├─── Opens data/error.log (BufferedWriter, try-with-resources)
    │
    └─── For each rawLog string:
              │
              ├── Split on ","
              │
              ├── Parse fields → try-catch (NumberFormatException, AIOOBE)
              │       └── On error → write to error.log
              │
              ├── Check callId prefix
              │       ├── "DAT" → new DataSessionRecord(...)
              │       └── other → new VoiceCallRecord(...)
              │
              ├── If callerNumber == targetSubscriber
              │       └── subscriber.addRecord(cdr)
              │
    Subscriber.calculateTotalBill()
              │
              └── For each CDR in callHistory:
                      ├── VoiceCallRecord.calculateCost()   → $0.05/min
                      └── DataSessionRecord.calculateCost() → $0.02/MB
```

---

## Getting Started

### Prerequisites

| Requirement         | Version | Notes                                   |
|---|---|---|
| Java JDK            | 17+     | Project configured for OpenJDK 23.0.2   |
| VS Code             | Latest  | Recommended IDE                         |
| Java Extension Pack | Latest  | Required for VS Code Java support       |

### Installation

1. **Clone or download** the repository:
   ```bash
   git clone <repository-url>
   cd gto-platform
   ```

2. **Open in VS Code**:
   ```bash
   code .
   ```
   The workspace settings in `.vscode/settings.json` are pre-configured. VS Code will automatically recognize `src/` as the source root and compile output to `bin/`.

3. **Verify your JDK** is detected. Open the Command Palette (`Ctrl+Shift+P`) and run:
   ```
   Java: Configure Java Runtime
   ```

### Compiling

**Option A — VS Code (Recommended)**

Simply save any `.java` file. The Java Extension Pack compiles automatically in the background.

**Option B — PowerShell (Manual)**

From the project root:
```powershell
# Collect all Java source files and compile them to bin/
$files = Get-ChildItem src -Recurse -Filter *.java | Select-Object -ExpandProperty FullName
javac -d bin $files
```

### Running

```powershell
java -cp bin com.globitel.billing.BillingEngine
```

**Expected output:**
```
=== Globitel Billing Engine — Day 2 Finale (Aggregation) ===

  [!] ERROR parsing record -> Writing to error.log: CDR-00X,...
  [!] ERROR parsing record -> Writing to error.log: CDR-00Y,...

=== Billing complete. 7 total records processed. ===

--- Bill for Subscriber: 0799001001 ---
Total Records on file: 2
Total Amount Due: $X.XX
```

Malformed records are written to `data/error.log`. This file is appended to on each run.

### Resetting the Error Log

To clear the error log before a fresh run:
```powershell
Clear-Content data/error.log
```

---

## Project Roadmap

This platform is built incrementally over 4 days, each adding a new layer of Java expertise:

| Day | Theme                      | Key Concepts                                          | Status      |
|---|---|---|---|
| 1   | Basics & Control Flow      | Arrays, loops, `String.split()`, type parsing         | ✅ Done     |
| 2   | OOP, Exceptions & File I/O | Classes, interfaces, inheritance, try-with-resources  | ✅ Done     |
| 3   | Collections & Lambdas      | `ArrayList`, `HashSet`, `HashMap`, Streams API        | 🔲 Upcoming |
| 4   | Concurrency                | Threads, `Runnable`, `synchronized`, `AtomicInteger`  | 🔲 Upcoming |

See [`java_refresher_roadmap.md`](java_refresher_roadmap.md) for detailed per-day TODOs and review prompts.

---

## Directory Structure

```
gto-platform/
├── .vscode/
│   └── settings.json          ← Java Extension Pack config (JDK, src/bin paths)
├── .agents/                   ← AI agent workspace configurations
├── bin/                       ← Compiled .class files (auto-generated, excluded from search)
├── data/
│   └── error.log              ← Runtime error log for malformed CDR records
├── src/
│   └── com/
│       └── globitel/
│           ├── billing/
│           │   └── BillingEngine.java
│           ├── core/
│           │   ├── CallStatus.java
│           │   └── TariffConfiguration.java
│           └── model/
│               ├── Billable.java
│               ├── CallDetailRecord.java
│               ├── DataSessionRecord.java
│               ├── Subscriber.java
│               └── VoiceCallRecord.java
├── .gitignore                 ← Java-specific ignores (bin/, *.class, logs)
├── java_refresher_roadmap.md  ← 4-day learning roadmap with TODOs
└── README.md                  ← This file
```

---

## Key Design Decisions

| Decision                                               | Rationale                                                                                      |
|---|---|
| Abstract class over interface for `CallDetailRecord`   | Subclasses share mutable state (fields + getters/setters), not just a contract                 |
| Singleton for `TariffConfiguration`                    | Ensures a single, consistent rate source across the entire JVM — mirrors real config-loading patterns |
| `Math.ceil` for voice billing                          | Telecom billing convention: partial minutes are always charged as full minutes                 |
| `try-with-resources` for file I/O                      | Guarantees `BufferedWriter` is closed even if an exception propagates — prevents resource leaks |
| Nested `try-catch` inside outer try-with-resources     | Allows bad records to fail independently without aborting the entire batch                     |
