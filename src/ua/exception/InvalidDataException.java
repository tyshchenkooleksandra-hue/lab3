package ua.exception;

/**
 * Власне виключення для обробки помилок валідації даних,
 * наприклад, при читанні з файлу або створенні об'єктів.
 */
public class InvalidDataException extends RuntimeException {

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}