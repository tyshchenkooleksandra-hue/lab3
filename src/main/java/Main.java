import ua.exception.InvalidDataException;
import ua.model.Course;
import ua.model.Student;
import ua.model.enums.ExamType;
import ua.repository.CourseRepository;
import ua.repository.StudentRepository;

import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {
    private static final Logger LOGGER = Logger.getLogger("ua.Main");

    static {
        Logger rootLogger = Logger.getLogger("ua");
        rootLogger.setLevel(Level.INFO);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setFormatter(new SimpleFormatter());
        handler.setLevel(Level.ALL);
        rootLogger.addHandler(handler);
        rootLogger.setUseParentHandlers(false);
    }

    public static void main(String[] args) {
        LOGGER.info("--- STARTING VALIDATION DEMO ---");

        StudentRepository studentRepo = new StudentRepository();
        CourseRepository courseRepo = new CourseRepository();

        System.out.println("\n>>> SCENARIO 1: Creating invalid student (Accumulated Errors)");
        try {
            Student badStudent = new Student("", null);
        } catch (InvalidDataException e) {
            System.err.println("CAUGHT EXCEPTION: " + e.getMessage());
        }

        System.out.println("\n>>> SCENARIO 2: Setter Validation");
        try {
            Student goodStudent = new Student("Ivan", "Valid");
            studentRepo.add(goodStudent);
            System.out.println("Student created: " + goodStudent);

            System.out.println("Attempting to set empty name...");
            goodStudent.setFirstName("");

        } catch (InvalidDataException e) {
            System.err.println("CAUGHT EXCEPTION IN SETTER: " + e.getMessage());
        }

        System.out.println("\n>>> SCENARIO 3: Creating invalid Course");
        try {
            Course badCourse = new Course(null, -10, 0, ExamType.FINAL);
        } catch (InvalidDataException e) {
            System.err.println("CAUGHT EXCEPTION: " + e.getMessage());
        }

        System.out.println("\n>>> SCENARIO 4: Happy Path");
        try {
            Course validCourse = new Course("Java Advanced", 5, 40, ExamType.FINAL);
            courseRepo.add(validCourse);
            System.out.println("Successfully added: " + validCourse);
        } catch (Exception e) {
            e.printStackTrace();
        }

        LOGGER.info("--- DEMO FINISHED ---");
    }
}