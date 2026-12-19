package SalleDeSport.interfaces;

import java.util.List;

@FunctionalInterface
public interface Validator<T> {

    List<String> validate(T target);

    default void validateOrThrow(T target) {
        List<String> errors = validate(target);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}