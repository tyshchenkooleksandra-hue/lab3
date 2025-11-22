package ua.repository;

import ua.model.BaseEntity;
import ua.model.Course;
import ua.model.Enrollment;
import ua.model.Student;

import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class StudentRepository extends GenericRepository<Student> {

    private static final Logger LOGGER = Logger.getLogger(StudentRepository.class.getName());

    public StudentRepository() {
        super(BaseEntity::getId);
    }

    public List<Student> findByNameContains(String part) {
        LOGGER.info("Searching students by name part: " + part);
        return getAll().stream()
                .filter(s -> s.getFirstName().contains(part) || s.getLastName().contains(part))
                .collect(Collectors.toList());
    }

    public Set<Course> getAllEnrolledCourses() {
        LOGGER.info("Getting all unique enrolled courses (flatMap)");
        return getAll().stream()
                .flatMap(student -> student.getEnrollments().stream())
                .map(Enrollment::getCourse)
                .collect(Collectors.toSet());
    }
}