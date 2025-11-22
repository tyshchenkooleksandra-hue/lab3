package ua.repository;

import ua.model.BaseEntity;
import ua.model.Course;

import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CourseRepository extends GenericRepository<Course> {

    private static final Logger LOGGER = Logger.getLogger(CourseRepository.class.getName());

    public CourseRepository() {
        super(BaseEntity::getId);
    }

    public List<Course> findByCreditsRange(int min, int max) {
        LOGGER.info("Searching courses credits " + min + "-" + max);
        return getAll().stream()
                .filter(c -> c.getCredits() >= min && c.getCredits() <= max)
                .collect(Collectors.toList());
    }

    public List<String> getAllTitles() {
        return getAll().stream()
                .map(Course::getTitle)
                .collect(Collectors.toList());
    }

    public int getTotalDuration() {
        LOGGER.info("Calculating total duration (reduce)");
        return getAll().stream()
                .map(Course::getDuration)
                .reduce(0, Integer::sum);
    }

    public long countHeavySearch(int minDuration) {
        return getAll().parallelStream()
                .filter(c -> {
                    try { Thread.sleep(1); } catch (InterruptedException e) { }
                    return c.getDuration() > minDuration;
                })
                .count();
    }
}