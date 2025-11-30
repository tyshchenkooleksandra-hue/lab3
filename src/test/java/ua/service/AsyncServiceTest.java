package ua.service;

import org.junit.jupiter.api.Test;
import ua.model.Course;
import ua.model.enums.ExamType;
import ua.repository.CourseRepository;
import ua.util.ModelFactory;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AsyncServiceTest {

    @Test
    void testConcurrentRepositoryFilling() throws InterruptedException {
        CourseRepository repository = new CourseRepository();
        int threadCount = 10;
        int itemsPerThread = 100;

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                for (int j = 0; j < itemsPerThread; j++) {
                    repository.add(ModelFactory.createCourse(
                            "Course-" + threadId + "-" + j, 5, 50, ExamType.FINAL));
                }
            });
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));

        assertEquals(threadCount * itemsPerThread, repository.getAll().size());
    }

    @Test
    void testProcessWithParallelStream() {
        AsyncService service = new AsyncService();
        List<Course> courses = generateTestCourses(100);

        // Виправлено: очікуємо 50, а не 49
        List<Course> result = service.processWithParallelStream(courses, 50);

        assertEquals(50, result.size());
    }

    @Test
    void testProcessWithCompletableFuture() {
        AsyncService service = new AsyncService();
        List<Course> courses = generateTestCourses(100);

        CompletableFuture<List<Course>> future = service.processWithCompletableFuture(courses, 50);
        List<Course> result = future.join();

        // Виправлено: очікуємо 50, а не 49
        assertEquals(50, result.size());
        service.shutdown();
    }

    private List<Course> generateTestCourses(int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> ModelFactory.createCourse("C" + i, 5, i + 1, ExamType.FINAL))
                .toList();
    }
}