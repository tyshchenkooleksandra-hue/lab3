package ua.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import ua.exception.InvalidDataException;
import ua.model.enums.Departments;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Professor extends Person {
    private static final Logger LOGGER = Logger.getLogger(Professor.class.getName());

    private Departments department;
    @JsonIgnore
    private final List<Course> courses = new ArrayList<>();

    public Professor() { super("Unknown", "Unknown"); }

    public Professor(String firstName, String lastName, Departments department) {
        super("temp", "temp");
        LOGGER.info("Attempting to create Professor: " + firstName + " " + lastName);

        List<String> errors = new ArrayList<>();
        if (firstName == null || firstName.isBlank()) errors.add("First name: cannot be empty");
        if (lastName == null || lastName.isBlank()) errors.add("Last name: cannot be empty");
        if (department == null) errors.add("Department: cannot be null");

        if (!errors.isEmpty()) {
            String msg = String.join("; ", errors);
            LOGGER.log(Level.WARNING, "Validation failed for Professor: " + msg);
            throw new InvalidDataException(msg);
        }

        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
        LOGGER.info("Professor created successfully.");
    }

    public Departments getDepartment() { return department; }

    @Override
    public String toString() { return "Professor " + firstName + " " + lastName; }
}