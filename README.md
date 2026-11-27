# Student Records Manager

A Java Swing desktop application for managing student records. This project was built to demonstrate **I/O Streams**, **Utility Classes**, **Collections**, and **Event Handling** in Java.

## Overview

**Student Records Manager** lets users add, display, save, load, and undo student records through a simple graphical interface. It also includes a console-based search that runs alongside the GUI without freezing it.

## Features

- **Swing GUI** with fields for Student Name, Course, and Mark
- **Buttons**: Add, Save, Load, Display, Undo
- **Display area** using `JTextArea` inside a `JScrollPane`
- **Unique Student ID generation** using `Random`, with duplicate checks against existing records
- **Date/time capture** when a student is added using `GregorianCalendar` and `Date`
- **Record storage** in `Vector<Student>`
- **Record traversal/display** using `Enumeration` (`elements()`, `hasMoreElements()`, `nextElement()`)
- **Undo support** using `Stack<Student>` (`push()`, `pop()`, `peek()`, `empty()`)
- **Save to file** (`students.txt`) using character streams (`FileWriter` / `BufferedWriter`)
- **Backup file** (`students.bak`) created using byte stream (`FileOutputStream`)
- **Load from file** using `FileReader` / `BufferedReader` and `StringTokenizer`
- **Console search** by student name using `Scanner` on a separate thread
- **Validation and error handling** with `NumberFormatException`, `IOException`, and `JOptionPane`

## Project Structure

```text
.
├── .gitignore
├── README.md
├── Student.java                  # Student model (ID, name, course, mark, date added)
├── StudentRecordsManager.java    # Main Swing GUI, events, collections, file I/O
├── StudentSearch.java            # Console-based search using Scanner (Runnable thread)
└── students.txt                  # Sample student records data file
```

## Requirements

- **Java 17** (or compatible JDK 17+)
- Windows Command Prompt / PowerShell (instructions below use Windows Command Prompt)
- No external libraries required

## Compile and Run (Windows Command Prompt)

1. Open **Command Prompt**.
2. Navigate to the project folder:

   ```bat
   cd C:\path\to\Student-Records-Manager-Program2
   ```

3. Verify Java installation:

   ```bat
   javac -version
   java -version
   ```

4. Compile all Java source files:

   ```bat
   javac *.java
   ```

5. Run the application:

   ```bat
   java StudentRecordsManager
   ```

The Swing GUI will open, and the console will also prompt for student name searches.

## How to Use

### GUI Buttons

- **Add**: Enter Name, Course, and Mark (0–100), then click Add. A unique random ID and timestamp are generated automatically.
- **Display**: Shows all current student records in the display area.
- **Save**: Saves all records to `students.txt` and creates a backup `students.bak`.
- **Load**: Loads records from `students.txt`, rebuilds the record list, and refreshes the display.
- **Undo**: Removes the most recently added student from both the undo stack and the main record list.

### Console Search

When the app starts, the console displays a search prompt:

```text
Enter student name to search (or 'exit'):
```

- Type a student name to search (case-insensitive).
- Type `exit` to stop the console search.
- The GUI remains usable while the console search waits for input.

## Data File Format (`students.txt`)

Records are stored one per line, with comma-separated fields:

```text
studentId,name,course,mark,dateAdded
```

Example:

```text
4821,Alice Johnson,Computer Science,85.5,26/11/2026 09:15:30
7354,Brian Smith,Information Systems,92.0,26/11/2026 09:18:45
1902,Carol Lee,Software Engineering,78.0,26/11/2026 09:22:10
```

## Backup File

When **Save** is clicked, the application also creates `students.bak` using `FileOutputStream` (byte stream) as a backup copy of the saved records.

## Validation and Error Handling

- **Empty fields**: User is prompted to fill in Name, Course, and Mark.
- **Invalid mark format**: `NumberFormatException` is caught and an error dialog is shown.
- **Mark range**: Marks must be between `0` and `100`.
- **File errors**: `IOException` is handled during save/load with user-friendly messages.
- **Undo on empty stack**: Displays a warning if there are no records to undo.

## Key Java Concepts Demonstrated

| Concept | Usage |
|---|---|
| `Swing` (`JFrame`, `JTextField`, `JButton`, `JTextArea`, `JScrollPane`) | Graphical user interface |
| `ActionListener` | Handles button click events |
| `WindowAdapter` / `WindowListener` | Handles window closing confirmation |
| `Random` | Generates unique student IDs, checking existing records to prevent duplicates |
| `Date`, `GregorianCalendar` | Captures record creation date/time |
| `Vector<Student>` | Stores student records |
| `Enumeration` | Traverses and displays records (`elements()`, `hasMoreElements()`, `nextElement()`) |
| `Stack<Student>` | Undo functionality (`push()`, `pop()`, `peek()`, `empty()`) |
| `FileWriter`, `BufferedWriter` | Saves records to `students.txt` (character stream) |
| `FileOutputStream` | Creates `students.bak` (byte stream) |
| `FileReader`, `BufferedReader` | Loads records from `students.txt` |
| `StringTokenizer` | Parses comma-separated fields during load |
| `Scanner` | Console-based student name search |
| `IOException`, `NumberFormatException` | Exception handling |
| `JOptionPane` | User feedback dialogs |

## Notes

- Compiled `.class` files and `students.bak` are ignored by `.gitignore`.
- Loading records rebuilds the in-memory list to avoid unnecessary duplication.
- The console search runs on a separate daemon thread so it does not block the Swing GUI.
