import ua.model.*;
import ua.model.enums.ExamType;
import ua.repository.CourseRepository;
import ua.repository.StudentRepository;
import ua.util.ModelFactory;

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

        StudentRepository studentRepo = new StudentRepository();
        CourseRepository courseRepo = new CourseRepository();

        LOGGER.info("Repositories created.");

        Student s1 = ModelFactory.createStudent("Іван", "Петров");
        Student s2 = ModelFactory.createStudent("Марія", "Сидорова");
        Student s3 = ModelFactory.createStudent("Андрій", "Петров");
        Student s4 = ModelFactory.createStudent("Віталій", "Абраменко");

        Course c1 = ModelFactory.createCourse("Databases", 4, 30, ExamType.FINAL);
        Course c2 = ModelFactory.createCourse("OOP in Java", 5, 40, ExamType.FINAL);
        Course c3 = ModelFactory.createCourse("Algorithms", 5, 35, ExamType.MIDTERM);

        studentRepo.add(s1);
        studentRepo.add(s2);
        studentRepo.add(s3);
        studentRepo.add(s4);

        courseRepo.add(c1);
        courseRepo.add(c2);
        courseRepo.add(c3);

        System.out.println("\n--- Students (Unsorted) ---");
        studentRepo.getAll().forEach(System.out::println);

        System.out.println("\n--- Students (Sorted by Last Name - Natural) ---");
        studentRepo.getSortedByLastName().forEach(System.out::println);

        System.out.println("\n--- Students (Sorted by First Name) ---");
        studentRepo.getSortedByFirstName().forEach(System.out::println);

        System.out.println("\n--- Courses (Unsorted) ---");
        courseRepo.getAll().forEach(System.out::println);

        System.out.println("\n--- Courses (Sorted by Title - Natural) ---");
        courseRepo.getSortedByTitle().forEach(System.out::println);

        System.out.println("\n--- Courses (Sorted by Credits) ---");
        courseRepo.getSortedByCredits().forEach(System.out::println);

        System.out.println("\n--- Courses (Sorted by Duration) ---");
        courseRepo.getSortedByDuration().forEach(System.out::println);

        System.out.println("\n--- Students (Sorted by ID DESC) ---");
        studentRepo.sortByIdentity("DESC").forEach(System.out::println);

        LOGGER.info("Application shutting down.");
    }
}