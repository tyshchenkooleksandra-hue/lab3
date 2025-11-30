import ua.exception.InvalidDataException;
import ua.model.Course;
import ua.model.Student;
import ua.model.enums.ExamType;
import ua.repository.CourseRepository;
import ua.repository.StudentRepository;
import ua.util.ValidatorUtil;

import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger("ua.Main");

    static {
        System.setProperty("java.util.logging.SimpleFormatter.format", "[%1$tF %1$tT] %5$s %n");
    }

    public static void main(String[] args) {
        LOGGER.info("--- STARTING BEAN VALIDATION DEMO ---");

        StudentRepository studentRepo = new StudentRepository();
        CourseRepository courseRepo = new CourseRepository();

        // 1. Спроба створити невалідного студента
        System.out.println("\n>>> SCENARIO 1: Invalid Student (Bean Validation)");
        try {
            new Student("", "");
        } catch (InvalidDataException e) {
            System.err.println("CAUGHT EXCEPTION: " + e.getMessage());
        }

        // 2. Валідація через сеттери
        System.out.println("\n>>> SCENARIO 2: Validating modified object");
        try {
            Student s = new Student("Valid", "Name");
            s.setFirstName("");
            ValidatorUtil.validate(s);

        } catch (InvalidDataException e) {
            System.err.println("CAUGHT EXCEPTION ON VALIDATE: " + e.getMessage());
        }

        System.out.println("\n>>> SCENARIO 3: Invalid Course");
        try {
            new Course(null, -5, 10, ExamType.FINAL);
        } catch (InvalidDataException e) {
            System.err.println("CAUGHT EXCEPTION: " + e.getMessage());
        }

        // 4. Успішне створення
        System.out.println("\n>>> SCENARIO 4: Happy Path");
        try {
            Course c = new Course("Java Enterprise", 5, 40, ExamType.FINAL);
            courseRepo.add(c);
            System.out.println("Success: " + c);
        } catch (Exception e) {
            e.printStackTrace();
        }

        LOGGER.info("--- DEMO FINISHED ---");
    }
}