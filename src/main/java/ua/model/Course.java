package ua.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ua.model.enums.ExamType;
import java.util.ArrayList;
import java.util.List;

public class Course extends BaseEntity implements Comparable<Course> {
    private String title;
    private int credits;
    private int duration;
    private ExamType examType;

    @JsonIgnore
    private Professor professor;

    @JsonIgnore
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Course() {
    }

    public Course(String title, int credits, int duration, ExamType examType) {
        super();
        this.title = title;
        this.credits = credits;
        this.duration = duration;
        this.examType = examType;
    }

    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public int getDuration() { return duration; }
    public ExamType getExamType() { return examType; }

    public void addEnrollment(Enrollment enrollment) {
        enrollments.add(enrollment);
    }

    public void assignProfessor(Professor professor) {
        this.professor = professor;
    }

    @Override
    public int compareTo(Course other) {
        return this.title.compareTo(other.title);
    }

    @Override
    public String toString() {
        return "Course{" + title + ", credits=" + credits + "}";
    }
}