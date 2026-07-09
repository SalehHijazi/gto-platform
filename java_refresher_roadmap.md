# Globitel Telecom Operations Platform - 4-Day Java Refresher Roadmap

## Day 1: Basics, Control Flow, Built-in Classes
**Phase:** 1. Data Ingestion
* **Deliverable:** The core parsing engine that reads raw log strings and extracts basic data.
* **Content:** Arrays, the `for-each` loop, `String.split()`, and basic console I/O.
* **Creation Prompt:** "TODO 1: Write a for-each loop to iterate through rawLogs. TODO 2: Inside the loop, use .split(",") to break each log into its components. TODO 3: Extract the 'Status' string and print it to verify the split works."
* **Review Prompt:** "I will verify your loop syntax and array indexing. We will discuss string immutability in Java and how `split` works under the hood."

**Phase:** 2. Data Transformation
* **Deliverable:** Accumulating total call duration from the string logs.
* **Content:** Wrapper classes (`Integer.parseInt()`), arithmetic operators, and local variable scoping.
* **Creation Prompt:** "TODO 4: Extract the 'Duration' from the split array. TODO 5: Convert it from a String to an int. TODO 6: Accumulate the total duration for all SUCCESS calls and print the final result."
* **Review Prompt:** "I will review your type conversion logic and accumulator variable scope. We'll discuss what happens when `parseInt` encounters invalid data (introducing exceptions conceptually)."

---

## Day 2: OOP, File I/O, Exceptions
**Phase:** 1. Object-Oriented Refactoring
* **Deliverable:** A strongly-typed `CallDetailRecord` (CDR) domain object to replace raw string arrays.
* **Content:** Classes, Objects, Encapsulation (private fields, getters/setters), and Constructors.
* **Creation Prompt:** "TODO 1: Create a new class `CallDetailRecord` with appropriate private fields. TODO 2: Generate a constructor and getters. TODO 3: Refactor the main loop to instantiate CDR objects instead of just printing strings."
* **Review Prompt:** "I will evaluate your encapsulation choices, discuss how objects are allocated in memory (Heap vs. Stack), and ensure proper constructor usage."

**Phase:** 2. Robust Error Handling & File I/O
* **Deliverable:** An error-logging mechanism that writes malformed logs to an `error.log` file.
* **Content:** `try-catch` blocks, Exception hierarchy (`NumberFormatException`, `IOException`), and `FileWriter` / `BufferedWriter` (or `Files` API).
* **Creation Prompt:** "TODO 4: Wrap the parsing logic in a try-catch block. TODO 5: When an exception occurs, write the raw invalid log string to a file named 'error.log'."
* **Review Prompt:** "I will check your exception handling scoping and verify that system resources are correctly closed (introducing try-with-resources). We will discuss Checked vs. Unchecked exceptions."

---

## Day 3: Collections & Lambdas
**Phase:** 1. Collections Framework Integration
* **Deliverable:** A scalable storage system using Lists, Sets, and Maps instead of fixed arrays.
* **Content:** `ArrayList`, `HashSet` (for unique customers), `HashMap` (for call frequencies), and Generics.
* **Creation Prompt:** "TODO 1: Store all created CDRs in a `List<CallDetailRecord>`. TODO 2: Extract all unique Source Numbers into a `Set<String>`. TODO 3: Create a `Map<String, Integer>` to count how many calls each Source Number made."
* **Review Prompt:** "I will evaluate your choice of implementations (e.g., why ArrayList over LinkedList). We will dive into how hashing works in `HashMap` and `HashSet`."

**Phase:** 2. Functional Programming with Lambdas
* **Deliverable:** Clean, functional data filtering and aggregations.
* **Content:** The Streams API, Lambdas (`->`), and Method References.
* **Creation Prompt:** "TODO 4: Use a Stream on your CDR List to filter only 'SUCCESS' calls. TODO 5: Map those calls to their durations. TODO 6: Sum the durations and print the total."
* **Review Prompt:** "I will review your lambda syntax for conciseness. We will discuss the difference between intermediate and terminal operations, and the concept of lazy evaluation."

---

## Day 4: Concurrency
**Phase:** 1. Multithreaded Ingestion
* **Deliverable:** Processing log entries in background threads to simulate high-throughput environments.
* **Content:** Threads, the `Runnable` interface, and the thread lifecycle.
* **Creation Prompt:** "TODO 1: Create a `LogProcessor` class that implements `Runnable`. TODO 2: Move the log processing logic into its `run()` method. TODO 3: Start multiple threads to process chunks of the logs."
* **Review Prompt:** "I will check how you instantiate and start threads. We will discuss the difference between `implements Runnable` and `extends Thread`, and the implications of context switching."

**Phase:** 2. Synchronization & Thread-Safety
* **Deliverable:** A concurrent, race-condition-free system for aggregating platform statistics.
* **Content:** `synchronized` keyword, Thread-safe collections (e.g., `ConcurrentHashMap`, `ConcurrentLinkedQueue`), and atomic operations.
* **Creation Prompt:** "TODO 4: Introduce a shared counter for total successful calls. TODO 5: Protect it from race conditions using `synchronized` or an `AtomicInteger`. TODO 6: Store processed CDRs in a `ConcurrentLinkedQueue`."
* **Review Prompt:** "I will inspect your code for potential race conditions or deadlocks. We will deeply analyze what happens when two threads access shared mutable state simultaneously."
