import com.fasterxml.jackson.core.type.TypeReference;
import ua.model.Course;
import ua.model.Student;
import ua.model.enums.ExamType;
import ua.repository.CourseRepository;
import ua.repository.StudentRepository;
import ua.service.AsyncService;
import ua.service.FileService;
import ua.util.ConfigManager;
import ua.util.ModelFactory;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {
    private static final Logger LOGGER = Logger.getLogger("ua.Main");

    static {
        System.setProperty("java.util.logging.SimpleFormatter.format", "[%1$tF %1$tT] [%4$-7s] %5$s %n");
        Logger rootLogger = Logger.getLogger("ua");
        rootLogger.setLevel(Level.INFO);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new SimpleFormatter());
        rootLogger.addHandler(handler);
        rootLogger.setUseParentHandlers(false);
    }

    public static void main(String[] args) {
        LOGGER.info("--- Lab 9: Concurrency Demo ---");

        String jsonPath = ConfigManager.get("data.students.json");
        String yamlPath = ConfigManager.get("data.courses.yaml");
        int dataCount = 2000;

        StudentRepository tempStudentRepo = new StudentRepository();
        CourseRepository tempCourseRepo = new CourseRepository();
        FileService<Student> studentFileService = new FileService<>();
        FileService<Course> courseFileService = new FileService<>();

        LOGGER.info("Generating " + dataCount + " items...");
        for (int i = 0; i < dataCount; i++) {
            tempStudentRepo.add(ModelFactory.createStudent("Student" + i, "Last" + i));
            tempCourseRepo.add(ModelFactory.createCourse("Course" + i, 5, (i % 100) + 1, ExamType.FINAL));
        }

        studentFileService.save(tempStudentRepo.getAll(), jsonPath);
        courseFileService.save(tempCourseRepo.getAll(), yamlPath);

        LOGGER.info("--- Parallel Loading from Files ---");
        long loadStart = System.currentTimeMillis();

        StudentRepository studentRepo = new StudentRepository();
        CourseRepository courseRepo = new CourseRepository();

        CompletableFuture<Void> studentsFuture = CompletableFuture.runAsync(() -> {
            LOGGER.info("Loading students in thread: " + Thread.currentThread().getName());
            List<Student> loaded = studentFileService.load(jsonPath, new TypeReference<>() {});
            loaded.forEach(studentRepo::add);
        });

        CompletableFuture<Void> coursesFuture = CompletableFuture.runAsync(() -> {
            LOGGER.info("Loading courses in thread: " + Thread.currentThread().getName());
            List<Course> loaded = courseFileService.load(yamlPath, new TypeReference<>() {});
            loaded.forEach(courseRepo::add);
        });

        CompletableFuture.allOf(studentsFuture, coursesFuture).join();

        long loadEnd = System.currentTimeMillis();
        LOGGER.info("Parallel load finished in " + (loadEnd - loadStart) + "ms");
        LOGGER.info("Students loaded: " + studentRepo.getAll().size());
        LOGGER.info("Courses loaded: " + courseRepo.getAll().size());

        LOGGER.info("--- Async Processing Benchmarks ---");
        AsyncService asyncService = new AsyncService();
        List<Course> allCourses = courseRepo.getAll();
        int filterDuration = 50;

        asyncService.processWithParallelStream(allCourses, filterDuration);

        asyncService.processWithExecutorService(allCourses, filterDuration);

        CompletableFuture<List<Course>> cfResult = asyncService.processWithCompletableFuture(allCourses, filterDuration);
        cfResult.join();

        asyncService.shutdown();
        LOGGER.info("--- Main Finished ---");
    }
}