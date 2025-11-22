package model;

/**
 * Exception thrown when a pet dies due to neglect.
 */
public class PetDeathException extends RuntimeException {
  /**
   * Creates a new PetDeathException with a message about the cause of death.
   *
   * @param cause The primary need that caused the death
   */
  public PetDeathException(Need cause) {
    super("Pet has died due to severe neglect of " + cause.name().toLowerCase() + ".");
  }

  /**
   * Creates a new PetDeathException with a message about general health deterioration.
   */
  public PetDeathException() {
    super("Pet has died due to severe neglect of multiple needs.");
  }
}
