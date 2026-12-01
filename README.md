# Student Result Processing System

A desktop GUI application built in **Java Swing** (`javax.swing`) and **Java File Handling** (`java.io`) to manage student marks, compute academic results, rank classmates, persist records in CSV format, and generate printable report cards.

---

## Features

- **Student Record Management**: Add, update, search (live filter by roll number or name), and delete student records via a clean two-pane Swing interface.
- **Automated Academic Calculations**:
  - **Total Marks**: Sum across 5 subjects (out of 500).
  - **Percentage & CGPA**: Computes percentage and converts to a 10-point CGPA (`Percentage / 9.5`, capped at `10.0`).
  - **Grading & Pass/Fail**: Assigns grades (`O`, `A+`, `A`, `B+`, `B`, `C`, `F`) and marks a student `PASS` only if all subjects meet the minimum passing threshold of `40`.
- **Dynamic Class Ranking**: Automatically ranks students by total marks (ties share the same rank) and displays live class statistics (total students, pass/fail count, class average, and class topper).
- **Persistent CSV Storage**: Automatically saves and reloads all student records from `students.csv` using UTF-8 buffered streams.
- **Report Card Preview & Export**: Live formatted report card preview inside the UI with one-click export to `.txt` for either a single selected student or the entire class.

---

## Subjects Configured

| Code | Subject Name | Max Marks | Pass Marks |
| :--- | :--- | :---: | :---: |
| **AJP** | Advanced Java Programming | 100 | 40 |
| **MAD** | Mobile Application Development | 100 | 40 |
| **STE** | Software Testing | 100 | 40 |
| **WBP** | Web Based Application Development | 100 | 40 |
| **ETI** | Emerging Trends in Computer Engineering | 100 | 40 |

*(Subject names, codes, and pass/max marks can be customized at the top of `StudentResultSystem.java`.)*

---

## Project Structure

```text
Student-Result-Processing-System/
├── StudentResultSystem.java   # Complete single-file Java Swing application
├── students.csv               # Auto-generated CSV database storing student records
├── .gitignore                 # Ignores compiled .class files and exported reports
└── README.md                  # Project documentation
```

---

## Prerequisites & How to Run

### Prerequisites
- **Java Development Kit (JDK) 8 or higher** installed locally
- A desktop environment (Windows, macOS, or Linux with GUI support)

### Compile & Execute
1. Clone or download this repository:
   ```bash
   git clone https://github.com<your-username>/<your-repo-name>.git
   cd <your-repo-name>
   ```
2. Compile the Java source file:
   ```bash
   javac StudentResultSystem.java
   ```
3. Run the application:
   ```bash
   java StudentResultSystem
   ```

---

## Grading Criteria

| Percentage | Grade |
| :--- | :---: |
| 90% and above | **O** |
| 80% – 89.99% | **A+** |
| 70% – 79.99% | **A** |
| 60% – 69.99% | **B+** |
| 50% – 59.99% | **B** |
| 40% – 49.99% | **C** |
| Below 40% (or `< 40` in any subject) | **F** |
