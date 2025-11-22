import ua.model.*;
import ua.model.enums.Departments;
import ua.model.enums.ExamType;
import ua.repository.CourseRepository;
import ua.repository.ProfessorRepository;
import ua.repository.StudentRepository;
import ua.util.ModelFactory;

import java.util.List;
import java.util.Set;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {

    private static final Logger LOGGER = Logger.getLogger("ua");

    static {
        LOGGER.setLevel(Level.INFO);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(handler);
        LOGGER.setUseParentHandlers(false);
    }

    public static void main(String[] args) {
        LOGGER.info("--- Application Starting ---");

        StudentRepository studentRepo = new StudentRepository();
        CourseRepository courseRepo = new CourseRepository();
        ProfessorRepository profRepo = new ProfessorRepository();

        createAndFillData(studentRepo, courseRepo, profRepo);

        System.out.println("\n--- Search: Courses with credits 4-5 ---");
        List<Course> creditCourses = courseRepo.findByCreditsRange(4, 5);
        creditCourses.forEach(System.out::println);

        System.out.println("\n--- FlatMap: All enrolled courses ---");
        Set<Course> uniqueCourses = studentRepo.getAllEnrolledCourses();
        uniqueCourses.forEach(c -> System.out.println("Course: " + c.getTitle()));

        System.out.println("\n--- Reduce: Total Duration ---");
        int totalDuration = courseRepo.getTotalDuration();
        System.out.println("Total hours: " + totalDuration);

        System.out.println("\n--- Filter: CS Professors ---");
        profRepo.findByDepartment(Departments.COMPUTER_SCIENCE)
                .forEach(System.out::println);

        performBenchmark();

        LOGGER.info("--- Application Finished ---");
    }

    private static void createAndFillData(StudentRepository sRepo, CourseRepository cRepo, ProfessorRepository pRepo) {
        Student s1 = ModelFactory.createStudent("Ivan", "Petrov");
        Student s2 = ModelFactory.createStudent("Maria", "Sidorova");
        Student s3 = ModelFactory.createStudent("Petro", "Ivanov");

        Course c1 = ModelFactory.createCourse("Java OOP", 5, 40, ExamType.FINAL);
        Course c2 = ModelFactory.createCourse("Databases", 4, 30, ExamType.FINAL);
        Course c3 = ModelFactory.createCourse("Philosophy", 3, 20, ExamType.MIDTERM);

        Professor p1 = ModelFactory.createProfessor("Elena", "Koval", Departments.COMPUTER_SCIENCE);
        Professor p2 = ModelFactory.createProfessor("Taras", "Shevchenko", Departments.LITERATURE);

        s1.enroll(c1);
        s1.enroll(c2);
        s2.enroll(c1);
        s3.enroll(c3);

        sRepo.add(s1); sRepo.add(s2); sRepo.add(s3);
        cRepo.add(c1); cRepo.add(c2); cRepo.add(c3);
        pRepo.add(p1); pRepo.add(p2);
    }

    private static void performBenchmark() {
        System.out.println("\n--- Performance Benchmark (Stream vs ParallelStream) ---");

        CourseRepository heavyRepo = new CourseRepository();
        for (int i = 0; i < 1000; i++) {
            heavyRepo.add(ModelFactory.createCourse("Course " + i, 5, (i % 100) + 1, ExamType.FINAL));
        }

        long start = System.currentTimeMillis();
        long count1 = heavyRepo.getAll().stream()
                .filter(c -> {
                    try { Thread.sleep(1); } catch (InterruptedException ignored) {}
                    return c.getDuration() > 50;
                }).count();
        long end = System.currentTimeMillis();
        System.out.println("Sequential Stream Time: " + (end - start) + "ms (Count: " + count1 + ")");

        start = System.currentTimeMillis();
        long count2 = heavyRepo.countHeavySearch(50);
        end = System.currentTimeMillis();
        System.out.println("Parallel Stream Time:   " + (end - start) + "ms (Count: " + count2 + ")");
    }
}