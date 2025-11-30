package ua.repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class GenericRepository<T> {

    private static final Logger LOGGER = Logger.getLogger(GenericRepository.class.getName());

    protected final Map<String, T> storage = new ConcurrentHashMap<>();
    private final IdentityExtractor<T> extractor;

    public GenericRepository(IdentityExtractor<T> extractor) {
        this.extractor = extractor;
    }

    public boolean add(T item) {
        String id = extractor.extract(item);
        if (storage.putIfAbsent(id, item) != null) {
            LOGGER.log(Level.WARNING, "Attempt to add duplicate item with ID: " + id);
            return false;
        }
        return true;
    }

    public boolean delete(T item) {
        String id = extractor.extract(item);
        return storage.remove(id) != null;
    }

    public Optional<T> findByIdentity(String identity) {
        return Optional.ofNullable(storage.get(identity));
    }

    public List<T> getAll() {
        return List.copyOf(storage.values());
    }

    protected List<T> getSorted(Comparator<? super T> comparator) {
        return storage.values().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
}