package ua.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ua.exception.InvalidDataException;
import ua.model.enums.ExamType;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Course extends BaseEntity implements Comparable<Course> {
    private static final Logger LOGGER = Logger.getLogger(Course.class.getName());

    private String title;
    private int credits;
    private int duration;
    private ExamType examType;

    @JsonIgnore
    private Professor professor;
    @JsonIgnore
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Course() {}

    public Course(String title, int credits, int duration, ExamType examType) {
        super();
        LOGGER.info("Attempting to create Course: " + title);
        List<String> errors = new ArrayList<>();

        if (title == null || title.isBlank()) {
            errors.add("Title: cannot be null or empty");
        }
        if (credits <= 0) {
            errors.add("Credits: must be greater than 0");
        }
        if (duration <= 0) {
            errors.add("Duration: must be greater than 0");
        }
        if (examType == null) {
            errors.add("ExamType: cannot be null");
        }

        if (!errors.isEmpty()) {
            String errorMsg = String.join("; ", errors);
            LOGGER.log(Level.WARNING, "Validation failed for Course: " + errorMsg);
            throw new InvalidDataException(errorMsg);
        }

        this.title = title;
        this.credits = credits;
        this.duration = duration;
        this.examType = examType;
        LOGGER.info("Course created successfully: " + title);
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) throw new InvalidDataException("Title: cannot be empty");
        this.title = title;
    }

    public void setCredits(int credits) {
        if (credits <= 0) throw new InvalidDataException("Credits: must be > 0");
        this.credits = credits;
    }

    public void setDuration(int duration) {
        if (duration <= 0) throw new InvalidDataException("Duration: must be > 0");
        this.duration = duration;
    }

    public void setExamType(ExamType examType) {
        if (examType == null) throw new InvalidDataException("ExamType: cannot be null");
        this.examType = examType;
    }

    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public int getDuration() { return duration; }
    public ExamType getExamType() { return examType; }

    public void addEnrollment(Enrollment enrollment) { enrollments.add(enrollment); }
    public void assignProfessor(Professor professor) { this.professor = professor; }

    @Override
    public int compareTo(Course o) { return this.title.compareTo(o.title); }
    @Override
    public String toString() { return "Course{" + title + "}"; }
}