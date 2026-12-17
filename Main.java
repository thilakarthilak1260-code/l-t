package com.lt.studentmanagement;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final StudentManager manager = new StudentManager();

    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("       STUDENT MANAGEMENT SYSTEM");
        System.out.println("======================================");

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> addStudent();
                case 2 -> viewStudents();
                case 3 -> searchStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> {
                    running = false;
                    System.out.println("Thank you for using the system!");
                }
                default -> System.out.println("Invalid choice. Please select 1-6.");
            }
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n--------------- MENU ---------------");
        System.out.println("1. Add student");
        System.out.println("2. View all students");
        System.out.println("3. Search student by ID");
        System.out.println("4. Update student");
        System.out.println("5. Delete student");
        System.out.println("6. Exit");
        System.out.println("------------------------------------");
    }

    private static void addStudent() {
        int id = readInt("Student ID: ");
        if (manager.findById(id).isPresent()) {
            System.out.println("That student ID already exists.");
            return;
        }

        String name = readText("Student name: ");
        String course = readText("Course: ");
        String phone = readText("Phone number: ");

        manager.add(new Student(id, name, course, phone));
        System.out.println("Student added successfully.");
    }

    private static void viewStudents() {
        List<Student> students = manager.getAll();
        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        printHeader();
        students.forEach(System.out::println);
    }

    private static void searchStudent() {
        int id = readInt("Enter student ID to search: ");
        manager.findById(id).ifPresentOrElse(
                student -> {
                    printHeader();
                    System.out.println(student);
                },
                () -> System.out.println("Student not found.")
        );
    }

    private static void updateStudent() {
        int id = readInt("Enter student ID to update: ");
        if (manager.findById(id).isEmpty()) {
            System.out.println("Student not found.");
            return;
        }

        String name = readText("New name: ");
        String course = readText("New course: ");
        String phone = readText("New phone number: ");

        manager.update(id, name, course, phone);
        System.out.println("Student updated successfully.");
    }

    private static void deleteStudent() {
        int id = readInt("Enter student ID to delete: ");
        if (manager.delete(id)) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println("Student not found.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static void printHeader() {
        System.out.printf("%-6s %-24s %-20s %-15s%n",
                "ID", "NAME", "COURSE", "PHONE");
        System.out.println("---------------------------------------------------------------------");
    }
}
