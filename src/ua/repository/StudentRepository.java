package ua.repository;

import ua.model.BaseEntity;
import ua.model.Person;
import ua.model.Student;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class StudentRepository extends GenericRepository<Student> {

    private static final Logger LOGGER = Logger.getLogger(StudentRepository.class.getName());

    public StudentRepository() {
        super(BaseEntity::getId);
    }

    public List<Student> getSortedByLastName() {
        LOGGER.info("Sorting students by last name (natural order)");
        return getSorted(Comparator.naturalOrder());
    }

    public List<Student> getSortedByFirstName() {
        LOGGER.info("Sorting students by first name");
        return getSorted(Person.BY_FIRST_NAME);
    }
}