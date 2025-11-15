package ua.repository;

import ua.model.BaseEntity;
import ua.model.Course;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Logger;

public class CourseRepository extends GenericRepository<Course> {

    private static final Logger LOGGER = Logger.getLogger(CourseRepository.class.getName());

    public CourseRepository() {
        super(BaseEntity::getId);
    }

    public List<Course> getSortedByTitle() {
        LOGGER.info("Sorting courses by title (natural order)");
        return getSorted(Comparator.naturalOrder());
    }

    public List<Course> getSortedByCredits() {
        LOGGER.info("Sorting courses by credits");
        return getSorted(Course.BY_CREDITS);
    }

    public List<Course> getSortedByDuration() {
        LOGGER.info("Sorting courses by duration (method reference)");
        Comparator<Course> byDuration = Comparator.comparing(Course::getDuration);
        return getSorted(byDuration);
    }
}