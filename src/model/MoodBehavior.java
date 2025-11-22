package model;

// Make sure PetConfig is accessible, e.g., via import model.PetConfig.*;
// Or pass specific config values if preferred.

/**
 * Interface defining mood-specific behaviors using the Strategy pattern.
 * Implementations of this interface define how a pet's needs change and how
 * effective actions are based on the pet's current mood (e.g., HAPPY, SAD).
 */
public interface MoodBehavior {
  /**
   * Gets the base rate at which a specific need decreases per step when the pet is in this mood
   * and *not* exhausted.
   *
   * @param need The need type (e.g., HUNGER, HYGIENE).
   * @return The rate at which the need decreases per step (typically a positive integer).
   */
  int getDecreaseRate(Need need);

  /**
   * Calculates the final effectiveness of a user action, considering the action type,
   * the pet's mood, and the current level of the targeted need
   * (to apply boosts if the need is low).
   * This combines the logic of determining base effectiveness
   * and applying need-based modifications.
   *
   * @param action           The action being performed (e.g., Action.FEED).
   * @param currentNeedValue The current numeric value of the need targeted by the action
   *                         (e.g., current hunger for FEED).
   * @return The final effectiveness value (points to be added to the need).
   */
  int getFinalEffectiveness(Action action, int currentNeedValue);

  /**
   * Gets the highly boosted effectiveness for the SLEEP action specifically when
   * the pet is exhausted. This overrides normal/boosted effectiveness calculations for sleep.
   *
   * @return The specific point value added to the SLEEP need when the SLEEP action
   *      is performed while the pet is exhausted.
   */
  int getExhaustedSleepEffectiveness();

  /**
   * Gets the side effect value of a specific action on a potentially different need.
   * E.g., PLAY might negatively impact SLEEP.
   *
   * @param action       The action being performed.
   * @param affectedNeed The need potentially affected by the side effect.
   * @return The value to add to the affectedNeed (can be negative). Returns 0 if no side effect.
   */
  int getSideEffect(Action action, Need affectedNeed);
}