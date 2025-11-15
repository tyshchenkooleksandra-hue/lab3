package ua.repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GenericRepository<T> {

    private static final Logger LOGGER = Logger.getLogger(GenericRepository.class.getName());

    private final Map<String, T> storage = new HashMap<>();
    private final IdentityExtractor<T> extractor;

    public GenericRepository(IdentityExtractor<T> extractor) {
        this.extractor = extractor;
    }

    public boolean add(T item) {
        String id = extractor.extract(item);
        if (storage.containsKey(id)) {
            LOGGER.log(Level.WARNING, "Attempt to add duplicate item with ID: " + id);
            return false;
        }
        storage.put(id, item);
        LOGGER.log(Level.INFO, "Added item with ID: " + id + " of type " + item.getClass().getSimpleName());
        return true;
    }

    public boolean delete(T item) {
        String id = extractor.extract(item);
        if (storage.remove(id) != null) {
            LOGGER.log(Level.INFO, "Deleted item with ID: " + id);
            return true;
        }
        LOGGER.log(Level.WARNING, "Attempt to delete non-existent item with ID: " + id);
        return false;
    }

    public List<T> getAll() {
        return List.copyOf(storage.values());
    }

    public Optional<T> findByIdentity(String identity) {
        LOGGER.log(Level.FINER, "Attempting to find item with ID: " + identity);
        return Optional.ofNullable(storage.get(identity));
    }
}