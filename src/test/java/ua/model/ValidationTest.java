package ua.model;

import org.junit.jupiter.api.Test;
import ua.exception.InvalidDataException;
import ua.model.enums.ExamType;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    @Test
    void testCreateValidStudent() {
        assertDoesNotThrow(() -> new Student("John", "Doe"));
    }

    @Test
    void testCreateInvalidStudent_AccumulatesErrors() {
        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> new Student("", "")
        );

        String msg = exception.getMessage();
        assertTrue(msg.contains("First name"));
        assertTrue(msg.contains("Last name"));
    }

    @Test
    void testSetterValidation_Student() {
        Student s = new Student("Valid", "Name");

        assertThrows(InvalidDataException.class, () -> s.setFirstName(null));
        assertThrows(InvalidDataException.class, () -> s.setFirstName(""));
    }

    @Test
    void testCreateInvalidCourse() {
        InvalidDataException exception = assertThrows(
                InvalidDataException.class,
                () -> new Course(null, -5, 0, ExamType.FINAL)
        );

        String msg = exception.getMessage();
        assertTrue(msg.contains("Title"));
        assertTrue(msg.contains("Credits"));
        assertTrue(msg.contains("Duration"));
    }

    @Test
    void testSetterValidation_Course() {
        Course c = new Course("Valid", 5, 30, ExamType.FINAL);
        assertThrows(InvalidDataException.class, () -> c.setCredits(0));
    }
}