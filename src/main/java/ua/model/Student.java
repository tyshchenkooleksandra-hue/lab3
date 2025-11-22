package ua.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
        super(firstName, lastName);
    }

    public List<Enrollment> getEnrollments() {
        return List.copyOf(enrollments);
    }

    public Enrollment enroll(Course course) {
        boolean alreadyEnrolled = enrollments.stream()
                .anyMatch(e -> e.getCourse().equals(course));

        if (alreadyEnrolled) {
            String errorMsg = "Student " + getFirstName() + " is already enrolled in " + course.getTitle();
            LOGGER.log(Level.WARNING, errorMsg);
            throw new IllegalStateException(errorMsg);
        }

        Enrollment enrollment = new Enrollment(this, course, java.time.LocalDate.now());
        enrollments.add(enrollment);
        course.addEnrollment(enrollment);
        return enrollment;
    }

    @Override
    public String toString() {
        return "Student{" + firstName + " " + lastName + "}";
    }
}