package com.lt.studentmanagement;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudentTest {
    @Test
    void storesStudentDetails() {
        Student student = new Student(101, "Asha", "BCA", "9876543210");

        assertEquals(101, student.getId());
        assertEquals("Asha", student.getName());
        assertEquals("BCA", student.getCourse());
        assertEquals("9876543210", student.getPhone());
    }

    @Test
    void handlesNullTextFields() {
        Student student = new Student(102, null, null, null);

        assertEquals("", student.getName());
        assertEquals("", student.getCourse());
        assertEquals("", student.getPhone());
    }
}
