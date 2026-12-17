package com.lt.studentmanagement;

public class Student {
    private final int id;
    private String name;
    private String course;
    private String phone;

    public Student(int id, String name, String course, String phone) {
        this.id = id;
        this.name = normalize(name);
        this.course = normalize(course);
        this.phone = normalize(phone);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = normalize(name); }
    public void setCourse(String course) { this.course = normalize(course); }
    public void setPhone(String phone) { this.phone = normalize(phone); }

    private static String normalize(String value) {
        return value == null ? "" : value;
    }

    @Override
    public String toString() {
        return String.format("%-6d %-24s %-20s %-15s", id, name, course, phone);
    }
}
