package ua.model;

import java.time.LocalDate;

public class Enrollment {
    private Person person;
    private Course course;
    private LocalDate enrollmentDate;

    public Enrollment() {
    }

    public Enrollment(Person person, Course course, LocalDate enrollmentDate) {
        this.person = person;
        this.course = course;
        this.enrollmentDate = enrollmentDate;
    }

    public Person getPerson() { return person; }
    public Course getCourse() { return course; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
}