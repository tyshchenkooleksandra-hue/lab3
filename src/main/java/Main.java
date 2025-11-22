import com.fasterxml.jackson.core.type.TypeReference;
import ua.model.Course;
import ua.model.Student;
import ua.model.enums.ExamType;
import ua.repository.CourseRepository;
import ua.repository.StudentRepository;
import ua.service.FileService;
import ua.util.ConfigManager;
import ua.util.ModelFactory;

import java.util.List;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOGGER = Logger.getLogger("ua.Main");

    public static void main(String[] args) {
        System.setProperty("java.util.logging.SimpleFormatter.format", "[%1$tF %1$tT] %5$s %n");
        LOGGER.info("--- Start ---");

        String jsonPath = ConfigManager.get("data.students.json");
        String yamlPath = ConfigManager.get("data.courses.yaml");
        int count = ConfigManager.getInt("test.data.count");

        StudentRepository studentRepo = new StudentRepository();
        CourseRepository courseRepo = new CourseRepository();
        FileService<Student> studentFs = new FileService<>();
        FileService<Course> courseFs = new FileService<>();

        for (int i = 0; i < count; i++) {
            studentRepo.add(ModelFactory.createStudent("Student" + i, "Last" + i));
            courseRepo.add(ModelFactory.createCourse("Course" + i, 5, 30 + i, ExamType.FINAL));
        }

        try {
            studentFs.save(studentRepo.getAll(), jsonPath);
            courseFs.save(courseRepo.getAll(), yamlPath);

            List<Student> loadedStudents = studentFs.load(jsonPath, new TypeReference<>() {});
            List<Course> loadedCourses = courseFs.load(yamlPath, new TypeReference<>() {});

            System.out.println("Loaded Students: " + loadedStudents.size());
            System.out.println("Loaded Courses: " + loadedCourses.size());

            if (!loadedStudents.isEmpty()) System.out.println("Sample: " + loadedStudents.getFirst());

        } catch (Exception e) {
            LOGGER.severe("Error: " + e.getMessage());
        }

        LOGGER.info("--- End ---");
    }
}