package model;

/**
 * Exception thrown when a pet refuses to interact due to exhaustion.
 * This indicates that the pet is too tired to engage in any activities and needs rest.
 */
public class PetRefusalException extends RuntimeException {
  public PetRefusalException() {
    super("The pet is exhausted and refuses to interact. Let it sleep first.");
  }
}
