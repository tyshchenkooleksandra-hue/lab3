package ua.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import ua.model.enums.Departments;
import ua.util.ValidatorUtil;

import java.util.ArrayList;
import java.util.List;

public class Professor extends Person {

    @NotNull(message = "Department cannot be null")
    private Departments department;

    @JsonIgnore
    private final List<Course> courses = new ArrayList<>();

    public Professor() { super("Unknown", "Unknown"); }

    public Professor(String firstName, String lastName, Departments department) {
        super(firstName, lastName);
        this.department = department;
        ValidatorUtil.validate(this);
    }

    public Departments getDepartment() { return department; }
    public void setDepartment(Departments department) { this.department = department; }

    @Override
    public String toString() { return "Professor " + firstName + " " + lastName; }
}