package ua.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ua.exception.InvalidDataException;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Student extends Person {
    private static final Logger LOGGER = Logger.getLogger(Student.class.getName());

    @JsonIgnore
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Student() {
        super("Unknown", "Unknown");
    }

    public Student(String firstName, String lastName) {
        super("temp", "temp");

        LOGGER.info("Attempting to create Student: " + firstName + " " + lastName);
        List<String> errors = new ArrayList<>();

        if (firstName == null || firstName.isBlank()) {
            errors.add("First name: cannot be null or empty");
        }
        if (lastName == null || lastName.isBlank()) {
            errors.add("Last name: cannot be null or empty");
        }

        if (!errors.isEmpty()) {
            String errorMessage = String.join("; ", errors);
            LOGGER.log(Level.WARNING, "Validation failed for Student: " + errorMessage);
            throw new InvalidDataException(errorMessage);
        }

        this.firstName = firstName;
        this.lastName = lastName;
        LOGGER.info("Student created successfully: " + this);
    }

    @Override
    public void setFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()) {
            String msg = "First name: cannot be null or empty";
            LOGGER.warning("Validation failed in setter: " + msg);
            throw new InvalidDataException(msg);
        }
        this.firstName = firstName;
    }

    @Override
    public void setLastName(String lastName) {
        if (lastName == null || lastName.isBlank()) {
            String msg = "Last name: cannot be null or empty";
            LOGGER.warning("Validation failed in setter: " + msg);
            throw new InvalidDataException(msg);
        }
        this.lastName = lastName;
    }

    public List<Enrollment> getEnrollments() {
        return List.copyOf(enrollments);
    }

    public Enrollment enroll(Course course) {
        boolean alreadyEnrolled = enrollments.stream()
                .anyMatch(e -> e.getCourse().equals(course));

        if (alreadyEnrolled) {
            throw new InvalidDataException("Student is already enrolled in course: " + course.getTitle());
        }

        Enrollment enrollment = new Enrollment(this, course, java.time.LocalDate.now());
        enrollments.add(enrollment);
        course.addEnrollment(enrollment);
        return enrollment;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}