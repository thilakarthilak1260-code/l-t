package com.lt.studentmanagement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StudentManager {
    private final List<Student> students = new ArrayList<>();
    private final Path dataFile = Path.of("students.txt");

    public StudentManager() {
        load();
    }

    public List<Student> getAll() {
        return new ArrayList<>(students);
    }

    public boolean add(Student student) {
        if (findById(student.getId()).isPresent()) {
            return false;
        }
        students.add(student);
        save();
        return true;
    }

    public boolean update(int id, String name, String course, String phone) {
        Optional<Student> result = findById(id);
        if (result.isEmpty()) {
            return false;
        }

        Student student = result.get();
        student.setName(name);
        student.setCourse(course);
        student.setPhone(phone);
        save();
        return true;
    }

    public boolean delete(int id) {
        boolean removed = students.removeIf(student -> student.getId() == id);
        if (removed) {
            save();
        }
        return removed;
    }

    public Optional<Student> findById(int id) {
        return students.stream()
                .filter(student -> student.getId() == id)
                .findFirst();
    }

    private void load() {
        if (!Files.exists(dataFile)) {
            return;
        }

        try {
            for (String line : Files.readAllLines(dataFile, StandardCharsets.UTF_8)) {
                String[] fields = line.split("\\t", -1);
                if (fields.length == 4) {
                    try {
                        students.add(new Student(
                                Integer.parseInt(fields[0]),
                                fields[1], fields[2], fields[3]));
                    } catch (NumberFormatException ignored) {
                        System.err.println("Skipping invalid student record: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load student data: " + e.getMessage());
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Student student : students) {
            lines.add(student.getId() + "\t"
                    + clean(student.getName()) + "\t"
                    + clean(student.getCourse()) + "\t"
                    + clean(student.getPhone()));
        }

        try {
            Files.write(dataFile, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not save student data: " + e.getMessage());
        }
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }
        return value.replace('\t', ' ')
                .replace('\n', ' ')
                .replace('\r', ' ');
    }
}
