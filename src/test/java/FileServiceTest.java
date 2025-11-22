import com.fasterxml.jackson.core.type.TypeReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ua.exception.DataSerializationException;
import ua.model.Course;
import ua.model.Student;
import ua.model.enums.ExamType;
import ua.service.FileService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileServiceTest {

    private FileService<Student> studentService;
    private FileService<Course> courseService;

    private final String JSON_FILE = "test_students.json";
    private final String YAML_FILE = "test_courses.yaml";

    @BeforeEach
    void setUp() {
        studentService = new FileService<>();
        courseService = new FileService<>();
    }

    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(Path.of(JSON_FILE));
        Files.deleteIfExists(Path.of(YAML_FILE));
    }

    @Test
    void testSaveAndLoadJson_Students() {
        List<Student> originalStudents = List.of(
                new Student("Alice", "Smith"),
                new Student("Bob", "Johnson")
        );

        studentService.save(originalStudents, JSON_FILE);

        File file = new File(JSON_FILE);
        assertTrue(file.exists());
        assertTrue(file.length() > 0);

        List<Student> loadedStudents = studentService.load(JSON_FILE, new TypeReference<>() {});

        assertNotNull(loadedStudents);
        assertEquals(originalStudents.size(), loadedStudents.size());

        assertEquals(originalStudents.get(0).getFirstName(), loadedStudents.get(0).getFirstName());
        assertEquals(originalStudents.get(0).getLastName(), loadedStudents.get(0).getLastName());
        assertEquals(originalStudents.get(1).getFirstName(), loadedStudents.get(1).getFirstName());
    }

    @Test
    void testSaveAndLoadYaml_Courses() {
        List<Course> originalCourses = List.of(
                new Course("Java Basics", 5, 40, ExamType.FINAL),
                new Course("Advanced SQL", 4, 30, ExamType.MIDTERM)
        );

        courseService.save(originalCourses, YAML_FILE);

        File file = new File(YAML_FILE);
        assertTrue(file.exists());
        assertTrue(file.length() > 0);

        List<Course> loadedCourses = courseService.load(YAML_FILE, new TypeReference<>() {});

        assertNotNull(loadedCourses);
        assertEquals(originalCourses.size(), loadedCourses.size());

        assertEquals(originalCourses.getFirst().getTitle(), loadedCourses.getFirst().getTitle());
        assertEquals(originalCourses.getFirst().getCredits(), loadedCourses.getFirst().getCredits());
        assertEquals(originalCourses.getFirst().getExamType(), loadedCourses.getFirst().getExamType());
    }

    @Test
    void testLoad_ThrowsException_WhenFileDoesNotExist() {
        String nonExistentFile = "ghost_file.json";

        DataSerializationException exception = assertThrows(
                DataSerializationException.class,
                () -> studentService.load(nonExistentFile, new TypeReference<>() {})
        );

        assertNotNull(exception.getMessage());
        assertTrue(exception.getMessage().contains("failed"));
    }

    @Test
    void testLoad_ThrowsException_WhenFileIsCorrupted() throws IOException {
        String corruptedFile = "corrupted.json";
        Path path = Path.of(corruptedFile);
        Files.writeString(path, "{ invalid json content ... ");

        try {
            DataSerializationException exception = assertThrows(
                    DataSerializationException.class,
                    () -> studentService.load(corruptedFile, new TypeReference<>() {})
            );

            assertNotNull(exception.getCause());
        } finally {
            Files.deleteIfExists(path);
        }
    }
}