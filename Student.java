package com.lt.studentmanagement;

public class Student {
    private final int id;
    private String name;
    private String course;
    private String phone;

    public Student(int id, String name, String course, String phone) {
        this.id = id;
        this.name = name == null ? "" : name;
        this.course = course == null ? "" : course;
        this.phone = phone == null ? "" : phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setCourse(String course) { this.course = course; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return String.format("%-6d %-24s %-20s %-15s",
                id, name, course, phone);
    }
}
