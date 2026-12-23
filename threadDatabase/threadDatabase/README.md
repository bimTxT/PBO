# Motorcycle Service Log (Log Servis Motor)

![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-007396?style=flat-square)
![MariaDB](https://img.shields.io/badge/Database-MariaDB-003545?style=flat-square&logo=mariadb&logoColor=white)
![Thread](https://img.shields.io/badge/Concurrency-Multithreading-6DB33F?style=flat-square)
![OOP](https://img.shields.io/badge/Architecture-OOP%20%7C%20DAO-8250DF?style=flat-square)
![Platform](https://img.shields.io/badge/Platform-Windows-0078D4?style=flat-square&logo=windows&logoColor=white)

Motorcycle Service Log (`ServisMotorGUI`) is a desktop CRUD application built with Java, Java Swing, and MariaDB to explore **Multithreading and Database Integration** for the Object-Oriented Programming course.

**Author:** Bima Satrio Khoiri Romadhon  
**Student ID:** F1D02510108

## Overview

Motorcycle Service Log lets users record, inspect, update, and delete vehicle maintenance histories—tracking license plate numbers, service types, and odometer readings (`kilometer`)—without freezing the user interface during database operations.

All JDBC queries run on dedicated background worker threads outside the Swing Event Dispatch Thread (EDT). While a query is running, action buttons are temporarily disabled and a live status indicator (`Status: Saving...`, `Updating...`, `Deleting...`, `Loading...`) informs the user, then UI updates are safely marshaled back onto the EDT through `SwingUtilities.invokeLater()`.

## Screenshots

<div align="center">

### 1. Main application window (Initial ready state)
<img src="images/ss1.png" alt="Main application window connected to MariaDB" width="580"/>

---

### 2. Adding a new service record (Create)
<img src="images/ss2.png" alt="Adding a new motorcycle service record" width="580"/>

---

### 3. Modifying an existing service record (Update)
<img src="images/ss3.png" alt="Updating a selected service record" width="580"/>

---

### 4. Removing a service record (Delete)
<img src="images/ss4.png" alt="Deleting a service record from the table" width="580"/>

---

</div>

## Features

- **Full CRUD operations:** create, read, update, and delete motorcycle service records directly from a clean desktop table view.
- **DAO architecture with JDBC transactions:** uses `PreparedStatement` parameter binding, `ResultSet` object mapping, and manual transaction control (`setAutoCommit(false)`, `commit()`, and `rollback()`) to keep data consistent.
- **Non-blocking UI (`DB on a Thread` -> `invokeLater` -> `GUI`):** executes database operations on background threads so the Swing window stays responsive even when queries experience latency.
- **Safe button & status feedback:** disables action buttons (`Simpan`, `Update`, `Hapus`, `Refresh`) on click to prevent duplicate submissions and updates the status label in real time.
- **Interactive table selection & validation:** clicking any row in `JTable` populates the input fields automatically, paired with empty-field and integer validation for odometer values.

## Project structure

```text
threadDatabase/
├── .vscode/
│   └── settings.json
├── images/
│   ├── ss1.png
│   ├── ss2.png
│   ├── ss3.png
│   └── ss4.png
├── lib/
│   └── mariadb-java-client-3.x.x.jar
├── src/
│   ├── CatatanServis.java
│   ├── ServisDAO.java
│   └── ServisMotorGUI.java
├── bin/
└── README.md
```

## Object-oriented design

The codebase separates responsibilities across three focused classes under `src/`:

1. `CatatanServis` (**Model**): encapsulates a single service record (`id`, `platNomor`, `jenisServis`, `kilometer`) using `private` fields and `public` getter methods.
2. `ServisDAO` (**Data Access Object**): isolates MariaDB JDBC connections, parameterized SQL queries (`INSERT`, `SELECT`, `UPDATE`, `DELETE`), `ResultSet` mapping into `List<CatatanServis>`, and explicit transaction management (`commit` and `rollback`).
3. `ServisMotorGUI` (**View & Controller**): extends `JFrame` to build the Swing form and `JTable`, handles button and row-selection events, manages button states and status labels, spawns worker threads for database tasks, and refreshes Swing components safely via `SwingUtilities.invokeLater()`.

## Database schema

Create the `bengkel_db` database and `riwayat_servis` table in MariaDB before running the application:

```sql
CREATE DATABASE bengkel_db;
USE bengkel_db;

CREATE TABLE riwayat_servis (
    id INT AUTO_INCREMENT PRIMARY KEY,
    plat_nomor VARCHAR(15) NOT NULL,
    jenis_servis VARCHAR(100) NOT NULL,
    kilometer INT NOT NULL
);
```

- `id`: auto-incrementing primary key (`INT`).
- `plat_nomor`: vehicle license plate number (`VARCHAR(15)`).
- `jenis_servis`: description of maintenance or oil change performed (`VARCHAR(100)`).
- `kilometer`: odometer reading at the time of service (`INT`).

## Requirements

- Java Development Kit (JDK) 17 or newer (compatible with JDK 11+)
- MariaDB Server running on `localhost:3306`
- MariaDB Connector/J (`mariadb-java-client-3.x.x.jar`) placed inside the `lib/` folder

## How to compile and run

### Manual compile and run (Windows CMD)

1. Compile all Java source files into `bin/`:

```bat
mkdir bin
javac -cp "lib/*;src" -d bin src/*.java
```

2. Run the application:

```bat
java -cp "lib/*;bin" ServisMotorGUI
```

### Database configuration

By default, `ServisDAO.java` connects using the following credentials:

- **URL:** `jdbc:mariadb://localhost:3306/bengkel_db`
- **User:** `root`
- **Password:** `""` (empty)

If your local MariaDB instance uses a custom port or password, update the `URL`, `USER`, and `PASS` constants at the top of `src/ServisDAO.java` and recompile.