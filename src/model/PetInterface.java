package model;

import java.util.Map;

/**
 * Interface representing the core functionalities and queryable states of a virtual pet.
 * Defines the contract for interaction and state retrieval used by controllers and views.
 */
public interface PetInterface {

  /**
   * Advances the pet's internal state by one unit of time.
   * This typically involves decreasing needs based on the current mood and exhaustion state,
   * updating neglect counters, checking for state changes (like becoming exhausted or dying),
   * and potentially triggering automatic recovery mechanics.
   *
   * @throws IllegalStateException if the pet is already dead.
   * @throws PetDeathException if this step causes the pet to die.
   */
  void step() throws IllegalStateException, PetDeathException;

  /**
   * Applies a user-initiated interaction to the pet (e.g., feeding, playing).
   * The effects depend on the action, the pet's current mood, and potentially
   * its exhaustion state (some actions may be refused or have different effects).
   *
   * @param action The action to perform (e.g., Action.FEED, Action.PLAY).
   * @throws IllegalStateException if the pet is already dead.
   * @throws IllegalArgumentException if the action type is unknown or invalid.
   * @throws PetRefusalException if the pet is exhausted and refuses the action
   */
  void interactWith(Action action) throws IllegalStateException,
      IllegalArgumentException, PetRefusalException;

  /**
   * Returns an object encapsulating the current numeric values of the pet's core needs
   * (hunger, hygiene, social, sleep).
   *
   * @return A HealthStatus object containing the current need values. Returns null or indicates
   *      an invalid state if the pet is dead? (Consider defining behavior when dead).
   */
  HealthStatus getHealth();

  /**
   * Allows the pet's mood to be set externally.
   * @param mood The MoodEnum value to attempt to set. The internal logic might override
   *      this immediately (e.g., if the pet is exhausted).
   *
   * @deprecated This method can conflict with the pet's internal state logic
   *      (needs, exhaustion) which now largely dictates the mood. Use with caution,
   *      primarily for testing or specific debugging scenarios. Consider removing
   *      in future versions if mood becomes purely internally managed.
   */
  @Deprecated
  void setMood(MoodEnum mood);

  /**
   * Returns the primary emotional mood of the pet (e.g., HAPPY, SAD).
   * Note that this might not reflect the full state if the pet is also exhausted.
   * Use {@link #isExhausted()} to check for the exhaustion overlay state.
   *
   * @return The current MoodEnum value.
   */
  MoodEnum getMood();

  /**
   * Returns the name of the pet.
   *
   * @return The name of the pet as a String.
   */
  String getName();

  /**
   * Returns the type of the pet.
   *
   * @return The PetType enum value representing the pet's type.
   */
  PetType getPetType();

  /**
   * Checks if the pet is currently in the exhausted state (typically due to sleep reaching zero).
   *
   * @return true if the pet is exhausted, false otherwise.
   */
  boolean isExhausted();

  /**
   * Checks if the pet is currently alive. Actions and steps should typically not be
   * performed on a dead pet.
   *
   * @return true if the pet is alive, false otherwise.
   */
  boolean isAlive();

  /**
   * Retrieves the current warning message for the pet, if any.
   * The warning is cleared after being read, ensuring it is only returned once.
   *
   * @return The current warning message, or {@code null} if no warning exists.
   */
  String getCurrentWarning();

  /**
   * Retrieves the neglect counters for each need.
   * The neglect counters track how many steps a need has been below the low threshold.
   *
   * @return A map where the keys are the needs and the values are the neglect counters.
   */
  Map<Need, Integer> getNeglectCounters();
}
