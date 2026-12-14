# JavaProject
<img width="596" height="407" alt="image" src="https://github.com/user-attachments/assets/56d0c3b8-3d4b-450a-9aff-40ec90bbb8b2" />


# CareX24 – Healthcare Management System

### A Java-Based Terminal Application for Patient, Doctor, Appointment, Emergency and Billing Management

CareX24 is a console-based hospital management system designed to make the daily work of a small hospital or clinic easier, faster and more organised.

---

## 1. About the Project

In a hospital or clinic, staff handle many things at the same time: registering patients, keeping doctor details, booking appointments, attending emergency cases and preparing bills.

When all of this is done on paper or in separate files, records get lost, appointments clash and urgent cases can be missed.

CareX24 solves this by bringing everything into one place. Staff can register patients, manage doctors, book appointments, log emergency cases with a severity level and generate bills from a single terminal application backed by a MySQL database.

The project also demonstrates a producer/consumer thread for emergency cases, so a new emergency is announced the moment it is registered.

---

## 2. Key Features

### Patient Management
- Add new patients (name, age, gender, contact, address).
- View all patients and search for a patient.
- Update or delete patient records.

### Doctor Management
- Add doctors with specialization, experience, contact number and consultation fee.
- View, search, update and delete doctors.

### Appointment Management
- Book an appointment for a patient with a doctor, with date, time and reason.
- View all appointments or search by appointment ID.
- Update, cancel or delete an appointment.
- View all appointments of one patient.

### Emergency Management
- Register an emergency case with patient, location, severity and description.
- Severity levels: `Critical`, `High`, `Medium`, `Low`.
- Track case status:
  - `Open` – case registered.
  - `In Progress` – treatment has started.
  - `Resolved` – case closed.
- View all cases, search by case ID and view a patient's emergency history.
- New cases go into a thread-safe queue and a background **consumer thread** announces them instantly.

### Billing
- Generate a bill from the doctor's consultation fee plus other charges.
- Payment methods: `Cash`, `UPI`, `Card`, `Net Banking`.
- Payment status is `Paid` or `Partial` depending on the amount received.
- View all bills, search a bill by ID, or view all bills of a patient.

### Medical Records and Reports
- Store diagnosis, treatment and prescription for a patient visit.
- Export patients, doctors, appointments, emergencies and billing data to CSV reports.

---

## 3. Screenshots

**Main menu**
<p align="center"><img src="assets/menu.png" alt="Main menu and patient management" width="85%"></p>

**Emergency management with consumer thread**
<p align="center"><img src="assets/emergency.png" alt="Emergency management" width="85%"></p>

**Billing**
<p align="center"><img src="assets/billing.png" alt="Billing management" width="85%"></p>

---

## 4. Technology Stack

| Technology | Purpose |
|---|---|
| Java 11+ | Core application development |
| MySQL | Relational database management |
| JDBC (MySQL Connector/J) | Database connectivity |
| Java Threads and Collections | Emergency queue, producer/consumer |
| CSV file handling | Sample data and report export |
| VS Code | Development environment |

---

## 5. Architecture

<p align="center"><img src="assets/architecture.png" alt="CareX24 architecture" width="95%"></p>

The project has three layers: the **CLI** layer reads input and prints output, the **Service** layer holds the business logic and database queries, and the **Storage** layer is MySQL plus CSV files.

---

## 6. Project Structure

```
CareX24/
│
├── src/
│   ├── cli/
│   │   ├── CareX24CLI.java        (entry point, main menu)
│   │   ├── PatientMenu.java
│   │   ├── DoctorMenu.java
│   │   ├── AppointmentMenu.java
│   │   ├── EmergencyMenu.java
│   │   └── BillingMenu.java
│   │
│   ├── model/
│   │   ├── Patient.java
│   │   ├── Doctor.java
│   │   ├── Appointment.java
│   │   ├── EmergencyCase.java
│   │   ├── Bill.java
│   │   └── MedicalRecord.java
│   │
│   ├── service/
│   │   ├── PatientService.java
│   │   ├── DoctorService.java
│   │   ├── AppointmentService.java
│   │   ├── EmergencyService.java
│   │   ├── EmergencyQueue.java
│   │   ├── BillingService.java
│   │   ├── MedicalRecordService.java
│   │   ├── ReportService.java
│   │   └── CsvUtil.java
│   │
│   └── db/
│       └── DBConnection.java
│
├── lib/        (MySQL Connector/J jar)
├── data/       (sample CSV data)
├── reports/    (generated CSV reports)
├── database/
│   └── carex24.sql
└── README.md
```

---

## 7. Database Design

CareX24 uses a MySQL database named `CareX24`.

The main tables are:

- **patients**: patient details such as name, age, gender, contact and address.
- **doctors**: doctor details, specialization, experience, contact and consultation fee.
- **appointments**: which patient is booked with which doctor, with date, time, reason and status.
- **emergency_cases**: emergency details, severity, status and reporting time.
- **billing**: consultation fee, other charges, amount paid, payment method and status.

Medical records are stored in `data/medical_records.csv`. Patient and doctor IDs link the records across tables.

---

## 8. Application Workflow

1. Staff start CareX24 and the main menu appears.
2. A patient is registered under **Patient Management**.
3. Doctors are added under **Doctor Management**.
4. An appointment is booked for the patient with a doctor.
5. If an urgent case arrives, it is registered under **Emergency Management** with a severity level, and the consumer thread announces it.
6. The case status is updated from Open to In Progress and then Resolved.
7. After the visit, a bill is generated using the doctor's fee and other charges.
8. The payment is recorded as Paid or Partial.
9. Reports can be exported to CSV when needed.

---

## 9. How to Run the Project

### Prerequisites

- Java Development Kit (JDK 11 or above)
- MySQL Server
- Visual Studio Code (or another Java-compatible IDE)

### Step 1: Clone the Project

```bash
git clone https://github.com/g5-1246/JavaProject.git
cd JavaProject
```

### Step 2: Set Up the Database

1. Start your MySQL server.
2. Open MySQL Workbench.
3. Create the database and execute the SQL commands from `database/carex24.sql`:

```sql
CREATE DATABASE IF NOT EXISTS CareX24;
```

### Step 3: Configure Database Credentials

Open `src/db/DBConnection.java` and set your own MySQL details:

```java
private static final String URL = "jdbc:mysql://localhost:3306/CareX24";
private static final String USER = "root";
private static final String PASSWORD = "YOUR_MYSQL_PASSWORD";
```

Replace the placeholder with your own local MySQL password.

### Step 4: Compile the Project

```bash
# Linux / macOS
javac -cp "lib/*" -d out $(find src -name "*.java")

# Windows (PowerShell)
javac -cp "lib/*" -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

### Step 5: Run CareX24

```bash
# Linux / macOS
java -cp "out:lib/*" cli.CareX24CLI

# Windows
java -cp "out;lib/*" cli.CareX24CLI
```

The CareX24 terminal application will start and you can use the menus.

---

## 10. Future Enhancements

- Login system with separate roles for admin, doctor and receptionist.
- Graphical user interface using JavaFX or a web front-end.
- Online payment integration for bills.
- Appointment reminders and notifications.
- Automatic detection of clashing appointment slots.
- Printable PDF bills and reports.
- Unit tests using JUnit.

---

## 11. Project Objective

CareX24 aims to make hospital administration simpler by keeping patient, doctor, appointment, emergency and billing information in one organised system.

It demonstrates how Java, JDBC and MySQL, along with multithreading, can be used to solve a practical, real-world problem through a structured and easy-to-use application.

**CareX24 – Care Faster. Manage Better.**
