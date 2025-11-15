package ua.repository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class GenericRepository<T> {

    private static final Logger LOGGER = Logger.getLogger(GenericRepository.class.getName());

    protected final Map<String, T> storage = new HashMap<>();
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

    public Optional<T> findByIdentity(String identity) {
        LOGGER.log(Level.FINER, "Attempting to find item with ID: " + identity);
        return Optional.ofNullable(storage.get(identity));
    }

    public List<T> getAll() {
        return List.copyOf(storage.values());
    }

    public List<T> sortByIdentity(String order) {
        LOGGER.info("Sorting by identity " + order);

        Comparator<String> keyComparator = order.equalsIgnoreCase("DESC") ?
                Comparator.reverseOrder() :
                Comparator.naturalOrder();

        return storage.keySet().stream()
                .sorted(keyComparator)
                .map(storage::get)
                .collect(Collectors.toList());
    }

    protected List<T> getSorted(Comparator<? super T> comparator) {
        return storage.values().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }
}