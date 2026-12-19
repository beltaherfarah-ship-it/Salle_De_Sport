package SalleDeSport.exception;

public class EntityNotFoundException extends GymException {

    public EntityNotFoundException(String entityName, int id) {
        super(entityName + " with ID " + id + " was not found.");
    }
}