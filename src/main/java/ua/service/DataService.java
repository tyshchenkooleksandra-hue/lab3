package ua.service;

import ua.exception.InvalidDataException;
import ua.model.Course;
import ua.model.Professor;
import ua.model.Student;
import ua.model.enums.Departments;
import ua.model.enums.ExamType;
import ua.util.ModelFactory;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Сервіс для завантаження даних моделей з текстових файлів (CSV).
 */
public class DataService {

    private static final Logger LOGGER = Logger.getLogger(DataService.class.getName());
    private static final String CSV_DELIMITER = ",";

    public List<Professor> loadProfessors(String filePath) throws IOException {
        LOGGER.info("Attempting to load professors from: " + filePath);
        List<Professor> professors = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue; // Пропускаємо порожні рядки

                try {
                    String[] parts = line.split(CSV_DELIMITER);
                    if (parts.length != 3) {
                        throw new InvalidDataException("Invalid data format: expected 3 parts, got " + parts.length);
                    }
                    String firstName = parts[0].trim();
                    String lastName = parts[1].trim();
                    Departments dept = Departments.valueOf(parts[2].trim().toUpperCase());

                    professors.add(ModelFactory.createProfessor(firstName, lastName, dept));

                } catch (InvalidDataException | IllegalArgumentException e) {
                    LOGGER.log(Level.WARNING, "Skipping invalid professor line: " + line + ". Error: " + e.getMessage());
                }
            }
        }
        LOGGER.info("Successfully loaded " + professors.size() + " professors.");
        return professors;
    }

    public List<Student> loadStudents(String filePath) throws IOException {
        LOGGER.info("Attempting to load students from: " + filePath);
        List<Student> students = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                try {
                    String[] parts = line.split(CSV_DELIMITER);
                    if (parts.length != 2) {
                        throw new InvalidDataException("Invalid data format: expected 2 parts, got " + parts.length);
                    }
                    String firstName = parts[0].trim();
                    String lastName = parts[1].trim();
                    students.add(ModelFactory.createStudent(firstName, lastName));

                } catch (InvalidDataException e) {
                    LOGGER.log(Level.WARNING, "Skipping invalid student line: " + line + ". Error: " + e.getMessage());
                }
            }
        }
        LOGGER.info("Successfully loaded " + students.size() + " students.");
        return students;
    }

    public List<Course> loadCourses(String filePath) throws IOException {
        LOGGER.info("Attempting to load courses from: " + filePath);
        List<Course> courses = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                try {
                    String[] parts = line.split(CSV_DELIMITER);
                    if (parts.length != 4) {
                        throw new InvalidDataException("Invalid data format: expected 4 parts, got " + parts.length);
                    }
                    String title = parts[0].trim();
                    int credits = Integer.parseInt(parts[1].trim());
                    int duration = Integer.parseInt(parts[2].trim());
                    ExamType examType = ExamType.valueOf(parts[3].trim().toUpperCase());

                    courses.add(ModelFactory.createCourse(title, credits, duration, examType));

                } catch (InvalidDataException | IllegalArgumentException e) {
                    LOGGER.log(Level.WARNING, "Skipping invalid course line: " + line + ". Error: " + e.getMessage());
                }
            }
        }
        LOGGER.info("Successfully loaded " + courses.size() + " courses.");
        return courses;
    }
}