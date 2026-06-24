# 🎬 CineMax: High-Traffic Ticket Concurrency Engine

---
**Tags:** `java` `html5` `css3` `javascript-es6` `multithreading` `concurrency` `mutex-lock` `decoupled-architecture` `high-traffic-simulation` `microserver`
---

[![Java Version](https://img.shields.io/badge/Java-11%2B-orange.svg?style=flat-square)](https://www.oracle.com/java/)
[![Architecture](https://img.shields.io/badge/Architecture-Decoupled_MVC-blue.svg?style=flat-square)]()
[![Concurrency](https://img.shields.io/badge/Core-java.util.concurrent-red.svg?style=flat-square)]()
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=flat-square)](LICENSE)

A high-performance, real-time ticket booking platform simulation built to demonstrate advanced multi-threading architecture. Inspired by high-surge platforms like **BookMyShow** and **Ticketmaster**, this system simulates a sudden high-frequency rush of 30 virtual users aggressively fighting over a 24-seat movie theater matrix at the exact same millisecond. 

By leveraging **fine-grained structural locking**, the system guarantees **zero double-bookings** and maximum data integrity under load without sacrificing performance or blocking the entire web platform.

---

## 🛠️ System Architecture & Mechanics

This project is built using a modern, production-grade **decoupled architectural style**, keeping data management and visual presentation strictly separated.

```text
       ┌────────────────────────────────────────────────────────┐
       │               index.html (Frontend UI)                 │
       └───────────────────────────┬────────────────────────────┘
                                   │
              Fetch API Actions    │    JSON Seating Maps
              (Trigger /book)      ▼    (Poll /status)
       ┌────────────────────────────────────────────────────────┐
       │         BookingDashboard.java (Core Backend Engine)    │
       └───────────────────────────┬────────────────────────────┘
                                   │
                                   ▼
             [ ExecutorService Spawns 30 Worker Threads ]
                                   │
              ┌────────────────────┼────────────────────┐
              ▼                    ▼                    ▼
       [Thread 1: A1]       [Thread 2: A1]       [Thread 3: B5]
              │                    │                    │
              ▼                    ▼                    ▼
       Acquires Lock(A1)    Blocked on Lock(A1)   Acquires Lock(B5)
       Status -> "Booked"   Waits in Memory Queue Status -> "Booked"
              │                    │                    │
              ▼                    ▼                    ▼
       Releases Lock(A1)    Reads Status="Booked" Releases Lock(B5)
      (SUCCESS Log Generated)  (COLLISION Flagged) (SUCCESS Log Generated)
```

###  The Three Pillars of Concurrency Data Protection

1. **Fine-Grained Matrix Isolation:** Instead of applying a global synchronized block across the entire cinema seating grid (which slows down performance), every seat maps to an isolated `ReentrantLock` instance inside a `ConcurrentHashMap`.
2. **Mutual Exclusion Control (`lock.lock()`):** When concurrent worker threads attempt to book the exact same seat coordinate, only one thread can acquire the padlock. All other contesting threads are queued safely in memory.
3. **Atomic Verification:** The winning thread runs a `Thread.sleep(150)` operation to simulate standard payment gate latency. Once confirmed, it flips the seat index from `Available` to `Booked`. Late-arriving threads read this modified state and fail cleanly, preventing corrupted race conditions.

---

##  Features

* **Complete Frontend/Backend Separation:** Clean decoupled architecture utilizing a Java native `HttpServer` API engine streaming data directly to a clean HTML5/CSS3 client dashboard.
* **Massive Concurrency Surge Stress-Test:** Fires off 30 synchronized backend threads to showcase thread prioritization and operational stability.
* **Live Component Rendering:** Watch theater seats instantly animate from green (`Available`) to red (`Booked`) as live thread logs stream across the tracking console.
* **Zero System Bloat:** Written entirely with core Java concurrency tools—no external heavy frameworks, dependencies, or installation loops required.

---

##  Getting Started

### Prerequisites
Ensure your device has Java Developer Kit (JDK 11 or higher) installed:
```bash
java -version
```
## Performance Logs & State Dictionary

The interactive dashboard categorizes operations using specific live transmission flags:
- TRYING     🔘 Gray    A worker thread has successfully loaded and is requesting the lock for a specific seat coordinate.
- SUCCESS    🟢 Green   The thread successfully claimed the seat padlock and updated the memory register.
- COLLISION  🔴 Red     The thread was blocked by a lock, waited its turn, and found the seat had already been safely claimed.

## Technology Frameworks
- Backend Engine: Native Java SE Concurrency Utilities (java.util.concurrent)

- Multi-Threading Controllers: ExecutorService (Fixed Thread Pooling), ReentrantLock

- Network Routing Core: Built-in Framework com.sun.net.httpserver.HttpServer

- User Interface Vector: Vanilla HTML5, CSS3 Grid Animations, JavaScript ES6 Asynchronous Fetch API
