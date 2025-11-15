import ua.model.*;
import ua.model.enums.Departments;
import ua.model.enums.ExamType;
import ua.repository.GenericRepository;
import ua.repository.IdentityExtractor;
import ua.util.ModelFactory;

import java.util.Optional;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {

    private static final Logger LOGGER = Logger.getLogger("ua");

    static {
        LOGGER.setLevel(Level.ALL);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(handler);
        LOGGER.setUseParentHandlers(false);
    }

    public static void main(String[] args) {
        LOGGER.info("Application starting...");

        GenericRepository<Student> studentRepo = new GenericRepository<>(BaseEntity::getId);
        GenericRepository<Professor> profRepo = new GenericRepository<>(BaseEntity::getId);
        GenericRepository<Course> courseRepo = new GenericRepository<>(BaseEntity::getId);

        IdentityExtractor<Enrollment> enrollmentExtractor = e ->
                e.getPerson().getId() + ":" + e.getCourse().getId();
        GenericRepository<Enrollment> enrollmentRepo = new GenericRepository<>(enrollmentExtractor);

        LOGGER.info("Repositories created.");

        Student s1 = ModelFactory.createStudent("Іван", "Петров");
        Student s2 = ModelFactory.createStudent("Марія", "Сидорова");
        Professor prof = ModelFactory.createProfessor("Олена", "Іванова", Departments.COMPUTER_SCIENCE);
        Course oop = ModelFactory.createCourse("OOP in Java", 5, 30, ExamType.FINAL);

        studentRepo.add(s1);
        studentRepo.add(s2);
        profRepo.add(prof);
        courseRepo.add(oop);

        System.out.println("\n--- All Students in Repo ---");
        studentRepo.getAll().forEach(System.out::println);

        System.out.println("\n--- Finding Student by ID ---");
        String idToFind = s1.getId();
        LOGGER.info("Searching for student with ID: " + idToFind);

        Optional<Student> foundStudent = studentRepo.findByIdentity(idToFind);
        if (foundStudent.isPresent()) {
            System.out.println("Found: " + foundStudent.get());
        } else {
            System.out.println("Student not found.");
        }

        studentRepo.findByIdentity("non-existent-id");

        System.out.println("\n--- Attempting to add duplicate student ---");
        boolean addResult = studentRepo.add(s1);
        System.out.println("Result of adding duplicate: " + addResult);
        System.out.println("Total students after attempt: " + studentRepo.getAll().size());

        System.out.println("\n--- Working with Enrollments ---");
        Enrollment en1 = s1.enroll(oop);
        enrollmentRepo.add(en1);

        Enrollment en2_duplicate = ModelFactory.createEnrollment(s1, oop);
        boolean enrollResult = enrollmentRepo.add(en2_duplicate);

        System.out.println("Result of adding duplicate enrollment: " + enrollResult);
        System.out.println("Total enrollments: " + enrollmentRepo.getAll().size());

        System.out.println("\n--- Deleting item ---");
        studentRepo.delete(s1);
        System.out.println("Total students after delete: " + studentRepo.getAll().size());

        LOGGER.info("Application shutting down.");
    }
}