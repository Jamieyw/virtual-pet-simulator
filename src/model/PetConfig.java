package model;

/**
 * Central configuration class for all game balance constants and thresholds.
 * Prevents scattering magic numbers across different classes.
 * Uses inner interfaces to group related constants.
 */
public final class PetConfig {

  // Private constructor to prevent instantiation of this utility class.
  private PetConfig() {}

  /**
   * Defines core thresholds for needs and health levels.
   */
  public interface Thresholds {
    /** Maximum possible value for any need (100%). Represents a fully satisfied need. */
    int MAX_VALUE = 100;

    /** Minimum possible value for any need (0%). Represents a completely depleted need. */
    int MIN_VALUE = 0;

    /** Need level below which neglect starts counting and
     * interactions get boosted effectiveness. */
    int LOW_NEED = 30;

    /** Need level used primarily for mood checks. Needs below this contribute to sadness. */
    int MOOD_CHECK = 40;

    /** If this many needs are below MOOD_CHECK threshold, the pet may become sad. */
    int MIN_LOW_NEEDS_FOR_SAD_MOOD = 2;

    /** If this many needs are above MOOD_CHECK threshold, the pet may become happy. */
    int MAX_LOW_NEEDS_FOR_HAPPY_MOOD = 0;

    /** How many consecutive steps a pet can survive with
     * a critical need before dying due to neglect. */
    int MAX_NEGLECT_STEPS_BEFORE_DEATH = 5;
  }

  /**
   * Defines parameters for pet behavior when in a HAPPY mood.
   */
  public interface HappyMood {
    /** Rate at which needs decrease per step. */
    int DECREASE_RATE = 2;

    /** Base effectiveness points added to a need by a relevant action. */
    int NORMAL_EFFECTIVENESS = 15;

    /** Enhanced effectiveness when interacting with a need that is below LOW_NEED threshold. */
    int BOOSTED_EFFECTIVENESS = 25;

    /** Side effect on SLEEP need when PLAY action is performed. */
    int PLAY_TIREDNESS_SIDE_EFFECT = -5;
  }

  /**
   * Defines parameters for pet behavior when in a SAD mood.
   */
  public interface SadMood {
    /** Rate at which needs decrease per step (faster than happy). */
    int DECREASE_RATE = 4;


    // Base effectiveness varies by action when sad
    /** Base effectiveness for FEED action. */
    int FEED_EFFECTIVENESS = 15; // Still effective

    /** Base effectiveness for PLAY and SLEEP actions (reduced). */
    int PLAY_SLEEP_EFFECTIVENESS = 8;

    /** Base effectiveness for CLEAN action (ineffective). */
    int CLEAN_EFFECTIVENESS = 3;


    // Boosted effectiveness levels when need is below LOW_NEED threshold
    /** Boosted effectiveness for actions that were normally effective (FEED). */
    int BOOSTED_EFFECTIVENESS_FROM_NORMAL = 20;

    /** Boosted effectiveness for actions that had reduced effectiveness (PLAY, SLEEP). */
    int BOOSTED_EFFECTIVENESS_FROM_REDUCED = 15;

    /** Boosted effectiveness for actions that were ineffective (CLEAN). */
    int BOOSTED_EFFECTIVENESS_FROM_INEFFECTIVE = 8;

    /** Side effect on SLEEP need when PLAY action is performed (more tiring). */
    int PLAY_TIREDNESS_SIDE_EFFECT = -8;
  }

  /**
   * Defines parameters for pet behavior when EXHAUSTED.
   */
  public interface Exhaustion {
    /** Strong effectiveness for SLEEP action when exhausted. */
    int SLEEP_ACTION_EFFECTIVENESS = 30;
  }
}
