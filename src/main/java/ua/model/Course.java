package ua.model;

import com.fasterxml.jackson.annotation.JsonAutoDetect; // Імпорт
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ua.model.enums.ExamType;
import ua.util.ValidatorUtil;

import java.util.ArrayList;
import java.util.List;

// Ця анотація каже Jackson-у: "Дивись на поля напряму, ігноруй сеттери"
@JsonAutoDetect(fieldVisibility = JsonAutoDetect.Visibility.ANY, setterVisibility = JsonAutoDetect.Visibility.NONE)
public class Course extends BaseEntity implements Comparable<Course> {

    @NotBlank(message = "Title cannot be empty")
    private String title;

    @Min(value = 1, message = "Credits must be greater than 0")
    private int credits;

    @Min(value = 1, message = "Duration must be greater than 0")
    private int duration;

    @NotNull(message = "ExamType cannot be null")
    private ExamType examType;

    @JsonIgnore
    private Professor professor;

    @JsonIgnore
    private final List<Enrollment> enrollments = new ArrayList<>();

    public Course() {}

    public Course(String title, int credits, int duration, ExamType examType) {
        super();
        this.title = title;
        this.credits = credits;
        this.duration = duration;
        this.examType = examType;
        ValidatorUtil.validate(this);
    }

    public String getTitle() { return title; }

    public void setTitle(String title) {
        this.title = title;
        ValidatorUtil.validate(this);
    }

    public int getCredits() { return credits; }

    public void setCredits(int credits) {
        this.credits = credits;
        ValidatorUtil.validate(this);
    }

    public int getDuration() { return duration; }

    public void setDuration(int duration) {
        this.duration = duration;
        ValidatorUtil.validate(this);
    }

    public ExamType getExamType() { return examType; }

    public void setExamType(ExamType examType) {
        this.examType = examType;
        ValidatorUtil.validate(this);
    }

    public void addEnrollment(Enrollment enrollment) { enrollments.add(enrollment); }
    public void assignProfessor(Professor professor) { this.professor = professor; }

    @Override
    public int compareTo(Course other) { return this.title.compareTo(other.title); }

    @Override
    public String toString() { return "Course{" + title + "}"; }
}