package ua.web.listener;

import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ua.model.Course;
import ua.model.Student;
import ua.repository.CourseRepository;
import ua.repository.StudentRepository;
import ua.service.FileService;
import ua.util.AppContext;
import ua.util.ConfigManager;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

@WebListener
public class DataLoadListener implements ServletContextListener {

    private static final Logger LOGGER = Logger.getLogger(DataLoadListener.class.getName());

    @Override
    @SuppressWarnings("unchecked")
    public void contextInitialized(ServletContextEvent sce) {
        LOGGER.info("--- SERVER STARTING: Loading Data Asynchronously ---");

        String jsonPath = ConfigManager.get("data.students.json");
        String yamlPath = ConfigManager.get("data.courses.yaml");

        StudentRepository studentRepo = AppContext.get().getStudentRepository();
        CourseRepository courseRepo = AppContext.get().getCourseRepository();

        // Виправлення помилки типізації (Casting)
        FileService<Student> studentFileService = (FileService<Student>) AppContext.get().getFileService();
        FileService<Course> courseFileService = (FileService<Course>) AppContext.get().getFileService();

        CompletableFuture<Void> studentsFuture = CompletableFuture.runAsync(() -> {
            try {
                List<Student> loaded = studentFileService.load(jsonPath, new TypeReference<List<Student>>() {});
                loaded.forEach(studentRepo::add);
                LOGGER.info("Loaded " + loaded.size() + " students.");
            } catch (Exception e) {
                LOGGER.severe("Failed to load students: " + e.getMessage());
            }
        });

        CompletableFuture<Void> coursesFuture = CompletableFuture.runAsync(() -> {
            try {
                List<Course> loaded = courseFileService.load(yamlPath, new TypeReference<List<Course>>() {});
                loaded.forEach(courseRepo::add);
                LOGGER.info("Loaded " + loaded.size() + " courses.");
            } catch (Exception e) {
                LOGGER.severe("Failed to load courses: " + e.getMessage());
            }
        });

        CompletableFuture.allOf(studentsFuture, coursesFuture).join();
        LOGGER.info("--- DATA LOADING COMPLETE ---");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        LOGGER.info("Server stopping...");
    }
}