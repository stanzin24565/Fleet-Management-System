----Overview----

The Fleet Management System is a desktop-based Java application developed using Java Swing that simulates and manages multiple types of vehicles such as Cars, Trucks, Buses, Airplanes, and Cargo Ships.

The system focuses on concurrent vehicle operations, where each vehicle runs on a separate thread, allowing real-time simulation and monitoring.
It also demonstrates race conditions and their resolution using proper synchronization mechanisms.

---Key Features---

-->Supports multiple vehicle types:

Car

Truck

Bus

Airplane

Cargo Ship

---->
User-friendly GUI built with Java Swing

Each vehicle runs on an independent thread

Real-time vehicle status updates

Start, pause, resume, and stop vehicle simulations

Demonstration and handling of race conditions

Thread-safe operations using synchronization

Centralized fleet monitoring dashboard

----Tech Stack---
Category	Technology
Language	Java
GUI	Java Swing
Concurrency	Java Threads, Locks
Collections	Java Collections Framework
Design	Object-Oriented Programming
IDE	IntelliJ IDEA / Eclipse
---Concurrency Design
---Multithreading Model

Each vehicle implements Runnable

A separate thread is created per vehicle

Threads simulate vehicle movement, fuel usage, and status updates

 ------Race Condition Handling-------

Shared resources (fleet data, logs, counters) are protected using:

synchronized blocks

ReentrantLock

Demonstrates unsafe access vs safe access patterns

Prevents data inconsistency during concurrent updates

---------How to Run the Project---------
Run the Application

--->Run the main GUI file:

Simulator.java


In IntelliJ:

Right-click Simulator.java

Select Run 'Simulator.main()'

-----> GUI Features

Vehicle control panel (Add / Start / Stop vehicles)

Live simulation log window

Fleet statistics dashboard

Synchronization toggle (for observing race conditions)

Real-time counters and status labels

-----> Project Structure (Typical)
src/
├── gui/
│   ├── Simulator.java
│   ├── ControlPanel.java
├── vehicles/
│   ├── Vehicle.java
│   ├── Car.java
│   ├── Truck.java
│   ├── Bus.java
│   ├── Airplane.java
│   ├── CargoShip.java
├── manager/
│   ├── FleetManager.java
├── util/
│   ├── Logger.java
└── Main.java

------Race Condition Demonstration--------------

Multiple vehicle threads update shared fleet metrics

Unsynchronized access leads to inconsistent results

Synchronization ensures data integrity

Useful for understanding real-world concurrency issues
