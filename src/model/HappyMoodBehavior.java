package model;

import static model.PetConfig.Exhaustion.SLEEP_ACTION_EFFECTIVENESS;
import static model.PetConfig.HappyMood.BOOSTED_EFFECTIVENESS;
import static model.PetConfig.HappyMood.DECREASE_RATE;
import static model.PetConfig.HappyMood.NORMAL_EFFECTIVENESS;
import static model.PetConfig.HappyMood.PLAY_TIREDNESS_SIDE_EFFECT;
import static model.PetConfig.Thresholds.LOW_NEED;

/**
 * Implementation of pet behavior when in a happy mood.
 * Happy pets have slower needs decrease rates and normal interaction effectiveness.
 */
public class HappyMoodBehavior implements MoodBehavior {

  /**
   * Gets the base rate at which a specific need decreases per step when the pet is in this mood
   * and *not* exhausted.
   *
   * @param need The need type (e.g., HUNGER, HYGIENE).
   * @return The rate at which the need decreases per step (typically a positive integer).
   */
  @Override
  public int getDecreaseRate(Need need) {
    // All needs decrease at the same slow rate in happy mood
    return DECREASE_RATE; // Should be 2 based on PetConfig
  }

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
  @Override
  public int getFinalEffectiveness(Action action, int currentNeedValue) {
    // Base effectiveness is the same for all actions in happy mood
    int baseEffectiveness = NORMAL_EFFECTIVENESS;  // Should be 15 based on PetConfig

    // Apply boost if the need is low
    if (currentNeedValue < LOW_NEED) {  // LOW_NEED is 30
      return BOOSTED_EFFECTIVENESS;  // Should be 25 based on PetConfig
    } else {
      return baseEffectiveness;
    }
  }

  /**
   * Gets the highly boosted effectiveness for the SLEEP action specifically when
   * the pet is exhausted. This overrides normal/boosted effectiveness calculations for sleep.
   *
   * @return The specific point value added to the SLEEP need when the SLEEP action
   *      is performed while the pet is exhausted.
   */
  @Override
  public int getExhaustedSleepEffectiveness() {
    return SLEEP_ACTION_EFFECTIVENESS;
  }

  /**
   * Gets the side effect value of a specific action on a potentially different need.
   * E.g., PLAY might negatively impact SLEEP.
   *
   * @param action       The action being performed.
   * @param affectedNeed The need potentially affected by the side effect.
   * @return The value to add to the affectedNeed (can be negative). Returns 0 if no side effect.
   */
  @Override
  public int getSideEffect(Action action, Need affectedNeed) {
    // Only PLAY action has a side effect on SLEEP need
    if (action == Action.PLAY && affectedNeed == Need.SLEEP) {
      return PLAY_TIREDNESS_SIDE_EFFECT;  // Should be -5 based on PetConfig
    } else {
      return 0;  // No side effect for other actions or needs
    }
  }
}
