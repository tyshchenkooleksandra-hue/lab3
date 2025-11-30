package ua.util;

import ua.repository.CourseRepository;
import ua.repository.StudentRepository;
import ua.service.FileService;

public class AppContext {
    private static final AppContext INSTANCE = new AppContext();

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final FileService<?> fileService;

    private AppContext() {
        this.studentRepository = new StudentRepository();
        this.courseRepository = new CourseRepository();
        this.fileService = new FileService<>();
    }

    public static AppContext get() {
        return INSTANCE;
    }

    public StudentRepository getStudentRepository() {
        return studentRepository;
    }

    public CourseRepository getCourseRepository() {
        return courseRepository;
    }

    public FileService<?> getFileService() {
        return fileService;
    }
}