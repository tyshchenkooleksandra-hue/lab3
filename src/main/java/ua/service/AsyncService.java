package ua.service;

import ua.model.Course;

import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class AsyncService {
    private static final Logger LOGGER = Logger.getLogger(AsyncService.class.getName());
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    public List<Course> processWithParallelStream(List<Course> courses, int minDuration) {
        long start = System.currentTimeMillis();
        LOGGER.info("[ParallelStream] Started processing " + courses.size() + " items.");

        List<Course> result = courses.parallelStream()
                .filter(c -> heavyFilter(c, minDuration))
                .collect(Collectors.toList());

        long end = System.currentTimeMillis();
        LOGGER.info("[ParallelStream] Finished. Found: " + result.size() + ". Time: " + (end - start) + "ms");
        return result;
    }

    public List<Course> processWithExecutorService(List<Course> courses, int minDuration) {
        long start = System.currentTimeMillis();
        LOGGER.info("[ExecutorService] Started processing...");

        Callable<List<Course>> task = () -> {
            LOGGER.info("Worker thread: " + Thread.currentThread().getName());
            return courses.stream()
                    .filter(c -> heavyFilter(c, minDuration))
                    .collect(Collectors.toList());
        };

        try {
            Future<List<Course>> future = executor.submit(task);
            List<Course> result = future.get();

            long end = System.currentTimeMillis();
            LOGGER.info("[ExecutorService] Finished. Found: " + result.size() + ". Time: " + (end - start) + "ms");
            return result;
        } catch (InterruptedException | ExecutionException e) {
            LOGGER.log(Level.SEVERE, "Error in ExecutorService", e);
            return List.of();
        }
    }

    public CompletableFuture<List<Course>> processWithCompletableFuture(List<Course> courses, int minDuration) {
        long start = System.currentTimeMillis();
        LOGGER.info("[CompletableFuture] Started async task...");

        return CompletableFuture.supplyAsync(() -> {
                    LOGGER.info("Async thread: " + Thread.currentThread().getName());
                    return courses.stream()
                            .filter(c -> heavyFilter(c, minDuration))
                            .collect(Collectors.toList());
                }, executor)
                .handle((result, ex) -> {
                    if (ex != null) {
                        LOGGER.severe("Exception in CompletableFuture: " + ex.getMessage());
                        return List.of();
                    }
                    long end = System.currentTimeMillis();
                    LOGGER.info("[CompletableFuture] Finished. Found: " + result.size() + ". Time: " + (end - start) + "ms");
                    return result;
                });
    }

    private boolean heavyFilter(Course c, int minDuration) {
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return c.getDuration() > minDuration;
    }

    public void shutdown() {
        executor.shutdown();
    }
}