package model;

import static model.PetConfig.Exhaustion.SLEEP_ACTION_EFFECTIVENESS;
import static model.PetConfig.SadMood.BOOSTED_EFFECTIVENESS_FROM_INEFFECTIVE;
import static model.PetConfig.SadMood.BOOSTED_EFFECTIVENESS_FROM_NORMAL;
import static model.PetConfig.SadMood.BOOSTED_EFFECTIVENESS_FROM_REDUCED;
import static model.PetConfig.SadMood.CLEAN_EFFECTIVENESS;
import static model.PetConfig.SadMood.DECREASE_RATE;
import static model.PetConfig.SadMood.FEED_EFFECTIVENESS;
import static model.PetConfig.SadMood.PLAY_SLEEP_EFFECTIVENESS;
import static model.PetConfig.SadMood.PLAY_TIREDNESS_SIDE_EFFECT;
import static model.PetConfig.Thresholds.LOW_NEED;

/**
 * Implementation of pet behavior when in a sad mood.
 * Sad pets have faster needs decrease rates and reduced interaction effectiveness.
 */
class SadMoodBehavior implements MoodBehavior {

  /**
   * Gets the base rate at which a specific need decreases per step when the pet is in this mood
   * and *not* exhausted.
   *
   * @param need The need type (e.g., HUNGER, HYGIENE).
   * @return The rate at which the need decreases per step (typically a positive integer).
   */
  @Override
  public int getDecreaseRate(Need need) {
    return DECREASE_RATE;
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
    int baseEffectiveness;

    // Determine base effectiveness based on action in sad mood
    switch (action) {
      case FEED:
        baseEffectiveness = FEED_EFFECTIVENESS; // 15
        break;
      case PLAY:
        baseEffectiveness = PLAY_SLEEP_EFFECTIVENESS; // 8
        break;
      case SLEEP:
        baseEffectiveness = PLAY_SLEEP_EFFECTIVENESS; // 8
        break;
      case CLEAN:
        baseEffectiveness = CLEAN_EFFECTIVENESS; // 3
        break;
      default:
        baseEffectiveness = 0; // Should not happen
    }

    // Apply boost if the need is low, boost level depends on original effectiveness
    if (currentNeedValue < LOW_NEED) { // LOW_NEED is 30
      if (baseEffectiveness == FEED_EFFECTIVENESS) { // Was 15 (Normal)
        return BOOSTED_EFFECTIVENESS_FROM_NORMAL; // Becomes 20
      } else if (baseEffectiveness == PLAY_SLEEP_EFFECTIVENESS) { // Was 8 (Reduced)
        return BOOSTED_EFFECTIVENESS_FROM_REDUCED; // Becomes 15
      } else if (baseEffectiveness == CLEAN_EFFECTIVENESS) { // Was 3 (Ineffective)
        return BOOSTED_EFFECTIVENESS_FROM_INEFFECTIVE; // Becomes 8
      } else {
        return baseEffectiveness;
      }
    } else {
      return baseEffectiveness;
    }
  }

  /**
   * Gets the highly boosted effectiveness for the SLEEP action specifically when
   * the pet is exhausted. This overrides normal/boosted effectiveness calculations for sleep.
   * Implementations will likely return PetConfig.Exhaustion.SLEEP_ACTION_EFFECTIVENESS.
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
      return PLAY_TIREDNESS_SIDE_EFFECT;  // Should be -8 based on PetConfig
    } else {
      return 0;  // No side effect for other actions or needs
    }
  }
}