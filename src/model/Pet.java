package model;

import static model.PetConfig.Thresholds.LOW_NEED;
import static model.PetConfig.Thresholds.MAX_LOW_NEEDS_FOR_HAPPY_MOOD;
import static model.PetConfig.Thresholds.MAX_NEGLECT_STEPS_BEFORE_DEATH;
import static model.PetConfig.Thresholds.MAX_VALUE;
import static model.PetConfig.Thresholds.MIN_LOW_NEEDS_FOR_SAD_MOOD;
import static model.PetConfig.Thresholds.MIN_VALUE;
import static model.PetConfig.Thresholds.MOOD_CHECK;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a pet in the game, encapsulating its state, needs, and behaviors.
 * The pet can be interacted with through various actions (e.g., feeding, playing),
 * and its internal state is updated over time (e.g., needs decrease, mood changes).
 * The pet can also become exhausted or die based on its needs and interactions.
 */
public class Pet implements PetInterface {
  private String petName;
  private PetType petType;
  private String currentWarning = null;  // For death warnings

  private int hunger;
  private int hygiene;
  private int social;
  private int sleep;
  private MoodEnum mood;
  private MoodBehavior moodBehavior;

  private boolean isAlive;
  private boolean isExhausted;

  private Map<Need, Integer> neglectCounters;

  /**
   * Default constructor: Creates a pet with a default name and random avatar.
   */
  public Pet() {
    this(null, PetType.getRandom());  // Default name, random type
  }

  /**
   * Constructor to create a pet with a specific name and avatar type.
   * @param name The name for the pet.
   * @param type The avatar type for the pet.
   */
  public Pet(String name, PetType type) {
    this.petType = Objects.requireNonNullElse(type, PetType.getRandom());
    this.petName = Objects.requireNonNullElse(name, petType.getDisplayName());

    // Initialize needs to maximum
    this.hunger = MAX_VALUE;
    this.hygiene = MAX_VALUE;
    this.social = MAX_VALUE;
    this.sleep = MAX_VALUE;

    this.isAlive = true;
    this.isExhausted = false;
    this.mood = MoodEnum.HAPPY;
    this.moodBehavior = MoodBehaviorFactory.createBehavior(this.mood);

    // Initialize neglect counters
    this.neglectCounters = new HashMap<>();
    resetNeglectCounters();
  }

  /**
   * Resets all neglect counters to zero.
   */
  private void resetNeglectCounters() {
    for (Need need : Need.values()) {
      neglectCounters.put(need, 0);
    }
  }

  // --- Utility Methods ---
  /**
   * Clamps a value between MIN_VALUE and MAX_VALUE.
   * @param value The value to clamp.
   * @return The clamped value.
   */
  private int clamp(int value) {
    return Math.max(MIN_VALUE, Math.min(MAX_VALUE, value));
  }

  /**
   * Gets the current value of a specific need.
   * @param need The need to query.
   * @return The current value of the need.
   */
  private int getNeedValue(Need need) {
    return switch (need) {
      case HUNGER -> this.hunger;
      case HYGIENE -> this.hygiene;
      case SOCIAL -> this.social;
      case SLEEP -> this.sleep;
    };
  }

  /**
   * Sets the value of a specific need, clamping it within bounds.
   * @param need The need to modify.
   * @param value The new value.
   */
  private void setNeedValue(Need need, int value) {
    int clampedValue = clamp(value);
    switch (need) {
      case HUNGER -> this.hunger = clampedValue;
      case HYGIENE -> this.hygiene = clampedValue;
      case SOCIAL -> this.social = clampedValue;
      case SLEEP -> this.sleep = clampedValue;
      default -> {
        return;
      }
    }
  }

  // --- Core Logic Methods ---

  /**
   * Advances the pet's internal state by one unit of time.
   * This typically involves decreasing needs based on the current mood and exhaustion state,
   * updating neglect counters, checking for state changes (like becoming exhausted or dying),
   * and potentially triggering automatic recovery mechanics.
   *
   * @throws IllegalStateException if the pet is already dead.
   * @throws PetDeathException     if this step causes the pet to die.
   */
  @Override
  public void step() throws IllegalStateException, PetDeathException {
    if (!isAlive()) {
      throw new IllegalStateException("Cannot step a dead pet.");
    }

    // Step 1: Decrease Needs based on mood
    for (Need need : Need.values()) {
      int decreaseRate = moodBehavior.getDecreaseRate(need);
      setNeedValue(need, getNeedValue(need) - decreaseRate);
    }

    // Step 2: Update Neglect Counters (Increment if low)
    updateNeglectCounters();

    // Step 3: Check for Death
    checkForDeath();

    // Step 4: Update Exhaustion Status
    updateExhaustionStatus(); // Check if sleep hit 0

    // Step 5: Update Mood based on new need levels
    updateMoodBasedOnNeeds();
  }

  /**
   * Updates the pet's exhaustion status based on the sleep level.
   */
  private void updateExhaustionStatus() {
    if (this.sleep <= MIN_VALUE) {
      this.isExhausted = true;
      currentWarning = String.format("%s is exhausted and needs sleep.", petName);
    } else {  // this.sleep > MIN_VALUE
      this.isExhausted = false;
      if (currentWarning != null && currentWarning.contains("exhausted")) {
        currentWarning = null; // Clear warning if sleep is restored
      }
    }
  }

  /**
   * Updates the pet's mood based on its current needs.
   * Becomes SAD if enough needs are below the MOOD_CHECK threshold.
   * Becomes HAPPY otherwise.
   */
  private void updateMoodBasedOnNeeds() {
    int lowNeedCount = 0;
    for (Need need : Need.values()) {
      if (getNeedValue(need) < MOOD_CHECK) {
        lowNeedCount++;
      }
    }

    MoodEnum newMood;

    // HAPPY -> SAD: If the number of needs below MOOD_CHECK (40)
    // meets or exceeds the threshold defined by MIN_LOW_NEEDS_FOR_SAD_MOOD (2).
    if (mood == MoodEnum.HAPPY && lowNeedCount >= MIN_LOW_NEEDS_FOR_SAD_MOOD) {
      newMood = MoodEnum.SAD;
    // SAD -> HAPPY: If the number of needs below MOOD_CHECK (40)
    // is less than or equal to the threshold defined by MAX_LOW_NEEDS_FOR_HAPPY_MOOD (0).
    } else if (mood == MoodEnum.SAD && lowNeedCount <= MAX_LOW_NEEDS_FOR_HAPPY_MOOD) {
      newMood = MoodEnum.HAPPY;
    } else {
      return; // No mood change needed
    }

    setMood(newMood);
  }

  /**
   * Updates (increments) the neglect counters for needs that are below the low threshold.
   * Sets a warning if a need is close to causing death by neglect.
   * Called ONLY during the step() method. Does NOT reset counters itself.
   */
  private void updateNeglectCounters() {
    for (Need need : Need.values()) {
      if (getNeedValue(need) < LOW_NEED) {
        // Increment counter for the neglected need
        int currentNeglect = neglectCounters.getOrDefault(need, 0) + 1;
        neglectCounters.put(need, currentNeglect);

        // Set warning if death is imminent (one step away)
        if (currentNeglect == MAX_NEGLECT_STEPS_BEFORE_DEATH - 1) {
          this.currentWarning = String.format("%s is critically low on %s and needs attention!",
            petName, need.name());
        }
      }

      // NO else block - Counter is NOT reset here. Reset only happens in interactWith.

    }
  }

  /**
   * Checks for conditions that would cause the pet to die.
   * Throws PetDeathException if death occurs.
   * Sets a warning if death is imminent due to neglect.
   *
   * @throws PetDeathException if a death condition is met.
   */
  private void checkForDeath() throws PetDeathException {
    // Case 1: Death from hunger reaching 0
    if (hunger <= MIN_VALUE) {
      this.isAlive = false;
      throw new PetDeathException(Need.HUNGER);
    }

    // Case 2: Death from prolonged neglect below LOW_NEED
    for (Need need : Need.values()) {
      if (neglectCounters.getOrDefault(need, 0) >= MAX_NEGLECT_STEPS_BEFORE_DEATH) {
        this.isAlive = false;
        throw new PetDeathException(need);
      }
    }
  }

  /**
   * Applies a user-initiated interaction to the pet (e.g., feeding, playing).
   * The effects depend on the action, the pet's current mood, and potentially
   * its exhaustion state (some actions may be refused or have different effects).
   *
   * @param action The action to perform (e.g., Action.FEED, Action.PLAY).
   * @throws IllegalStateException    if the pet is already dead.
   * @throws IllegalArgumentException if the action type is unknown or invalid.
   * @throws PetRefusalException      if the pet is exhausted and refuses the action
   */
  @Override
  public void interactWith(Action action) throws IllegalStateException,
      IllegalArgumentException, PetRefusalException {
    if (!isAlive) {
      throw new IllegalStateException("Cannot interact with a dead pet.");
    }

    // Sleep Deprivation Check
    if (isExhausted && action != Action.SLEEP) {
      currentWarning = String.format("%s is too exhausted to do anything but sleep!", this.petName);
      throw new PetRefusalException();
    }

    // Determine targeted need
    Need targetNeed = switch (action) {
      case FEED -> Need.HUNGER;
      case CLEAN -> Need.HYGIENE;
      case PLAY -> Need.SOCIAL;
      case SLEEP -> Need.SLEEP;
    };

    int currentNeedValue = getNeedValue(targetNeed);
    int effectiveness;

    // If the pet is exhausted, apply the special sleep effectiveness
    // and update isExhausted status
    if (isExhausted && action == Action.SLEEP) {
      effectiveness = moodBehavior.getExhaustedSleepEffectiveness();
    } else {
      // Get the effectiveness based on mood, action and current need value
      effectiveness = moodBehavior.getFinalEffectiveness(action, currentNeedValue);
    }

    // Apply effectiveness to the targeted need
    setNeedValue(targetNeed, getNeedValue(targetNeed) + effectiveness);

    // --- Explicit Neglect Counter Reset ---
    // Reset the counter for the TARGET need because the user took this specific action.
    // This happens *regardless* of whether the need value crossed LOW_NEED.
    neglectCounters.put(targetNeed, 0);
    // Clear warning specifically related to this need if it existed
    if (currentWarning != null && currentWarning.contains(targetNeed.name())) {
      currentWarning = null;
    }

    // Apply side effects: i.e., Action.PLAY will affect Need.SLEEP, else side effect is 0
    for (Need sideEffectedNeed : Need.values()) {
      int sideEffect = moodBehavior.getSideEffect(action, sideEffectedNeed);
      if (sideEffect != 0) {
        setNeedValue(sideEffectedNeed, getNeedValue(sideEffectedNeed) + sideEffect);
      }
    }

    // Check for death
    checkForDeath();

    // Update status
    updateMoodBasedOnNeeds();
    updateExhaustionStatus();
  }

  /**
   * Returns an object encapsulating the current numeric values of the pet's core needs
   * (hunger, hygiene, social, sleep).
   *
   * @return A HealthStatus object containing the current need values. Returns null or indicates
   *        an invalid state if the pet is dead? (Consider defining behavior when dead).
   */
  @Override
  public HealthStatus getHealth() {
    return new HealthStatus(this.hunger, this.hygiene, this.social, this.sleep);
  }

  /**
   * Allows the pet's mood to be set externally.
   *
   * @param mood The MoodEnum value to attempt to set. The internal logic might override
   *             this immediately (e.g., if the pet is exhausted).
   * @deprecated This method can conflict with the pet's internal state logic
   *      (needs, exhaustion) which now largely dictates the mood. Use with caution,
   *      primarily for testing or specific debugging scenarios. Consider removing
   *      in future versions if mood becomes purely internally managed.
   */
  @Override
  public void setMood(MoodEnum mood) {
    this.mood = mood;
    this.moodBehavior = MoodBehaviorFactory.createBehavior(mood);
  }

  /**
   * Returns the primary emotional mood of the pet (e.g., HAPPY, SAD).
   * Note that this might not reflect the full state if the pet is also exhausted.
   * Use {@link #isExhausted()} to check for the exhaustion overlay state.
   *
   * @return The current MoodEnum value.
   */
  @Override
  public MoodEnum getMood() {
    return this.mood;
  }

  /**
   * Returns the name of the pet.
   *
   * @return The name of the pet as a String.
   */
  @Override
  public String getName() {
    return this.petName;
  }

  /**
   * Returns the type of the pet.
   *
   * @return The PetType enum value representing the pet's type.
   */
  @Override
  public PetType getPetType() {
    return this.petType;
  }

  /**
   * Checks if the pet is currently in the exhausted state (typically due to sleep reaching zero).
   *
   * @return true if the pet is exhausted, false otherwise.
   */
  @Override
  public boolean isExhausted() {
    return this.isExhausted;
  }

  /**
   * Checks if the pet is currently alive. Actions and steps should typically not be
   * performed on a dead pet.
   *
   * @return true if the pet is alive, false otherwise.
   */
  @Override
  public boolean isAlive() {
    return this.isAlive;
  }

  /**
   * Retrieves the current warning message for the pet, if any.
   * The warning is cleared after being read, ensuring it is only returned once.
   *
   * @return The current warning message, or {@code null} if no warning exists.
   */
  @Override
  public String getCurrentWarning() {
    String warning = this.currentWarning;
    // Clear the warning after it's been read
    this.currentWarning = null;
    return warning;
  }

  /**
  * Retrieves the neglect counters for each need.
  * The neglect counters track how many steps a need has been below the low threshold.
  *
  * @return A map where the keys are the needs and the values are the neglect counters.
  */
  @Override
  public Map<Need, Integer> getNeglectCounters() {
    return this.neglectCounters;
  }
}