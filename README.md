# Student Management System (Java)

A beginner-friendly console application written in Java. It lets you add, view, search, update, and delete student records.

## Features

- Add a student with ID, name, course, and phone number
- View all saved students
- Search by student ID
- Update student details
- Delete a student record
- Automatically save records to a local `students.txt` file

## Requirements

- Java Development Kit (JDK) 17 or later
- A terminal or command prompt

## Run the project

From the repository root, compile the source files:

```bash
javac -d out src/main/java/com/lt/studentmanagement/*.java
```

Run the application:

```bash
java -cp out com.lt.studentmanagement.Main
```

The program creates `students.txt` in the folder from which it is launched. This file stores local records and is excluded from Git by `.gitignore`.

## Project structure

```text
l-t/
├── src/
│   └── main/
│       └── java/
│           └── com/lt/studentmanagement/
│               ├── Main.java
│               ├── Student.java
│               └── StudentManager.java
├── .gitignore
└── README.md
```
