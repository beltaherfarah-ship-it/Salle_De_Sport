package SalleDeSport.exception;

import java.util.List;


public class ValidationException extends GymException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super("Invalid data: " + String.join("; ", errors));
        this.errors = List.copyOf(errors);
    }

    public ValidationException(String error) {
        this(List.of(error));
    }

    public List<String> getErrors() {
        return errors;
    }
}
