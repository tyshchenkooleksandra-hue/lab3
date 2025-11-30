package ua.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect; // Імпорт
import com.fasterxml.jackson.annotation.JsonIgnore;
import ua.exception.InvalidDataException;
import ua.util.ValidatorUtil;

import java.util.ArrayList;
import java.util.List;

@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, setterVisibility = JsonAutoDetect.Visibility.NONE)
public class Student extends Person {

    @JsonIgnore
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Student() {
        super("Unknown", "Unknown");
    }

    public Student(String firstName, String lastName) {
        super(firstName, lastName);
        ValidatorUtil.validate(this);
    }

    @Override
    public void setFirstName(String firstName) {
        this.firstName = firstName;
        ValidatorUtil.validate(this);
    }

    @Override
    public void setLastName(String lastName) {
        this.lastName = lastName;
        ValidatorUtil.validate(this);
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
        return "Student{" + firstName + " " + lastName + "}";
    }
}