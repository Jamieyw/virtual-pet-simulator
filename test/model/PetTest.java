package model;

import static model.PetConfig.Exhaustion;
import static model.PetConfig.HappyMood;
import static model.PetConfig.SadMood;
import static model.PetConfig.Thresholds.LOW_NEED;
import static model.PetConfig.Thresholds.MAX_NEGLECT_STEPS_BEFORE_DEATH;
import static model.PetConfig.Thresholds.MAX_VALUE;
import static model.PetConfig.Thresholds.MIN_VALUE;
import static model.PetConfig.Thresholds.MOOD_CHECK;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.Field;
import java.util.Arrays;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for the Pet class.
 * This class contains unit tests to verify the functionality of the Pet class.
 */
public class PetTest {

  private Pet pet;

  @Before
  public void setUp() {
    pet = new Pet(); // Uses default constructor
  }

  // --- Constructor Tests ---

  @Test
  public void testDefaultConstructor() {
    assertNotNull("Pet should not be null", pet);
    assertTrue("Pet should be alive initially", pet.isAlive());
    assertFalse("Pet should not be exhausted initially", pet.isExhausted());
    assertNotNull("Default pet type should not be null", pet.getPetType());
    assertTrue("Default pet type should be a valid PetType enum",
        Arrays.asList(PetType.values()).contains(pet.getPetType()));
    assertNotNull("Default pet name should not be null", pet.getName());
    assertEquals("Default name should match the display name of the default type",
        pet.getPetType().getDisplayName(), pet.getName());
    assertEquals("Initial mood should be HAPPY", MoodEnum.HAPPY, pet.getMood());
    assertEquals("Initial hunger should be MAX_VALUE", MAX_VALUE, pet.getHealth().getHunger());
    assertEquals("Initial hygiene should be MAX_VALUE", MAX_VALUE, pet.getHealth().getHygiene());
    assertEquals("Initial social should be MAX_VALUE", MAX_VALUE, pet.getHealth().getSocial());
    assertEquals("Initial sleep should be MAX_VALUE", MAX_VALUE, pet.getHealth().getSleep());
    assertNull("Initial warning should be null", pet.getCurrentWarning());
  }

  @Test
  public void testNamedConstructor() {
    String testName = "Sparky";
    PetType testType = PetType.ZOMBGUIN;
    Pet namedPet = new Pet(testName, testType);

    assertNotNull("Named pet should not be null", namedPet);
    assertTrue("Named pet should be alive initially", namedPet.isAlive());
    assertFalse("Pet should not be exhausted initially", pet.isExhausted());
    assertEquals("Pet name should match constructor argument", testName, namedPet.getName());
    assertEquals("Pet type should match constructor argument", testType, namedPet.getPetType());
    assertEquals("Named pet initial mood should be HAPPY", MoodEnum.HAPPY, namedPet.getMood());
    assertEquals("Named pet initial hunger should be MAX_VALUE",
        MAX_VALUE, namedPet.getHealth().getHunger());
    assertEquals("Named pet initial hygiene should be MAX_VALUE",
        MAX_VALUE, namedPet.getHealth().getHygiene());
    assertEquals("Named pet initial social should be MAX_VALUE",
        MAX_VALUE, namedPet.getHealth().getSocial());
    assertEquals("Named pet initial sleep should be MAX_VALUE",
        MAX_VALUE, namedPet.getHealth().getSleep());
  }

  @Test
  public void testConstructorNullName() {
    PetType testType = PetType.GIRAFF;
    Pet nullNamePet = new Pet(null, testType);
    assertNotNull(nullNamePet);
    assertEquals(testType.getDisplayName(), nullNamePet.getName());
  }

  @Test
  public void testConstructorNullType() {
    String testName = "Fluffy";
    Pet nullTypePet = new Pet(testName, null);
    assertNotNull(nullTypePet);
    assertNotNull(nullTypePet.getPetType());
  }

  // --- Step Method Tests ---

  @Test
  public void testStepHappyMood() {
    assertEquals(MoodEnum.HAPPY, pet.getMood());
    pet.step();
    assertEquals("Hunger should decrease by Happy rate",
        MAX_VALUE - HappyMood.DECREASE_RATE, pet.getHealth().getHunger());
    assertEquals("Hygiene should decrease by Happy rate",
        MAX_VALUE - HappyMood.DECREASE_RATE, pet.getHealth().getHygiene());
    assertEquals("Social should decrease by Happy rate",
        MAX_VALUE - HappyMood.DECREASE_RATE, pet.getHealth().getSocial());
    assertEquals("Sleep should decrease by Happy rate",
        MAX_VALUE - HappyMood.DECREASE_RATE, pet.getHealth().getSleep());
    assertTrue(pet.isAlive());
    assertFalse(pet.isExhausted());
  }

  @Test
  public void testStepSadMood() {
    pet.setMood(MoodEnum.SAD); // Force SAD mood for testing
    assertEquals(MoodEnum.SAD, pet.getMood());
    pet.step();
    assertEquals("Hunger should decrease by Sad rate",
        MAX_VALUE - SadMood.DECREASE_RATE, pet.getHealth().getHunger());
    assertEquals("Hygiene should decrease by Sad rate",
        MAX_VALUE - SadMood.DECREASE_RATE, pet.getHealth().getHygiene());
    assertEquals("Social should decrease by Sad rate",
        MAX_VALUE - SadMood.DECREASE_RATE, pet.getHealth().getSocial());
    assertEquals("Sleep should decrease by Sad rate",
        MAX_VALUE - SadMood.DECREASE_RATE, pet.getHealth().getSleep());
    assertTrue(pet.isAlive());
    assertFalse(pet.isExhausted());
  }

  // --- Reflection Helper Method ---
  /**
   * Sets a private field value on an object using reflection.
   *
   * @param targetObject The object whose field to set.
   * @param fieldName The exact name of the private field.
   * @param value The new value for the field.
   */
  private void setPrivateField(Object targetObject, String fieldName, Object value) {
    try {
      Field field = targetObject.getClass().getDeclaredField(fieldName);
      field.setAccessible(true); // Allow modification of private field
      field.set(targetObject, value);
    } catch (NoSuchFieldException e) {
      fail("Reflection failed: Field '" + fieldName + "' not found in "
          + targetObject.getClass().getName() + ". " + e.getMessage());
    } catch (IllegalAccessException e) {
      fail("Reflection failed: Cannot access field '" + fieldName + "'. " + e.getMessage());
    }
  }

  @Test
  public void testStepTriggersExhaustion() {
    // --- Setup using Reflection ---
    // Directly set sleep to the value it would have just before the step that causes exhaustion
    setPrivateField(pet, "sleep", 2);

    // Ensure other needs are high to prevent accidental death on the next step
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);

    // Verify initial state set by reflection
    assertEquals("Sleep should be set just above MIN via reflection",
        2, pet.getHealth().getSleep());
    assertEquals("Hunger should be set high via reflection",
        MAX_VALUE, pet.getHealth().getHunger());
    assertEquals("Hygiene should be set high via reflection",
        MAX_VALUE, pet.getHealth().getHygiene());
    assertEquals("Social should be set high via reflection",
        MAX_VALUE, pet.getHealth().getSocial());
    assertFalse("Pet should not be exhausted yet", pet.isExhausted());
    assertTrue("Pet should be alive before final step", pet.isAlive());
    // --- End Setup ---

    try {
      pet.step(); // This step should make sleep <= MIN_VALUE
    } catch (PetDeathException e) {
      fail("Pet died unexpectedly when testing exhaustion trigger");
    }

    assertEquals("Sleep should clamp at MIN_VALUE", MIN_VALUE, pet.getHealth().getSleep());
    assertTrue("Pet should be exhausted now", pet.isExhausted());
    assertTrue("Exhaustion warning should be present",
        pet.getCurrentWarning().contains("exhausted"));
  }

  @Test(expected = IllegalStateException.class)
  public void testStepWhenDead() {
    // Force pet death first
    try {
      while (pet.isAlive()) {
        pet.step();
      }
    } catch (PetDeathException e) {
      // Expected death
    }
    assertFalse("Pet should be dead", pet.isAlive());

    // Now try to step again, expecting IllegalStateException
    pet.step();
  }


  // --- Death Condition Tests ---

  @Test(expected = PetDeathException.class)
  public void testDeathByHungerViaStep() {
    // Setup: Set hunger just above minimum, others high
    setPrivateField(pet, "hunger", 2);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    assertEquals("Hunger should be set just above MIN via reflection",
        2, pet.getHealth().getHunger());
    assertTrue("Pet should be alive before final step", pet.isAlive());

    // Test Execution: The next step should cause death by hunger
    pet.step(); // This should throw PetDeathException
  }

  @Test
  public void testDeathByNeglectViaStep() {
    // Setup: Lower one need (Hygiene), keep others high
    setPrivateField(pet, "hygiene", LOW_NEED - 1); // i.e., 29
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    assertTrue("Hygiene should be below LOW_NEED",
        pet.getHealth().getHygiene() < LOW_NEED);

    // Test Execution: Keep stepping until neglect counter maxes out
    PetDeathException caughtException = null;
    try {
      // Step exactly MAX_NEGLECT_STEPS_BEFORE_DEATH times
      // Neglect counter starts at 0, increments *after* first step where need is low.
      // So, death occurs *after* the step where counter hits MAX_NEGLECT_STEPS_BEFORE_DEATH.
      for (int i = 1; i <= MAX_NEGLECT_STEPS_BEFORE_DEATH; i++) {
        assertTrue("Pet died prematurely at step " + i, pet.isAlive());
        pet.step(); // Step the pet

        // Check warning on the step *before* the final, death-causing step
        if (i == MAX_NEGLECT_STEPS_BEFORE_DEATH - 1) {
          String warning = pet.getCurrentWarning(); // Get potential warning AFTER step
          assertNotNull("Warning should appear step before death", warning);
          assertTrue("Warning should be for HYGIENE", warning.contains(Need.HYGIENE.name()));
        } else if (i < MAX_NEGLECT_STEPS_BEFORE_DEATH - 1) {
          assertNull("Warning should not appear yet", pet.getCurrentWarning());
        }
        // The exception should be thrown by the step call when i == MAX_NEGLECT_STEPS_BEFORE_DEATH
      }
      fail("PetDeathException was expected but not thrown after "
          + MAX_NEGLECT_STEPS_BEFORE_DEATH + " steps.");
    } catch (PetDeathException e) {
      caughtException = e;
    }

    // Assertions
    assertNotNull("PetDeathException should have been caught", caughtException);
    assertFalse("Pet should be dead after neglect", pet.isAlive());
    assertTrue("Exception message should mention HYGIENE",
        caughtException.getMessage().contains(Need.HYGIENE.name().toLowerCase()));
  }

  @Test
  public void testNeglectWarning() {
    // Setup: Lower one need (Hygiene), keep others high
    setPrivateField(pet, "hygiene", LOW_NEED - 1); // i.e., 29
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    // Test Execution: Step until one step before death
    String warning = null;
    try {
      // Step MAX_NEGLECT_STEPS_BEFORE_DEATH - 1 times
      for (int i = 1; i < MAX_NEGLECT_STEPS_BEFORE_DEATH; i++) {
        pet.step();
      }
      assertTrue("Pet should still be alive before final step", pet.isAlive());
      warning = pet.getCurrentWarning(); // Get warning AFTER the last step in the loop
    } catch (PetDeathException e) {
      fail("Pet died before warning could be checked");
    }

    // Assertions for Warning
    assertNotNull("Warning should exist one step before neglect death", warning);
    assertTrue("Warning should mention HYGIENE", warning.contains(Need.HYGIENE.name()));
    assertTrue("Warning should mention critically low", warning.contains("critically low"));

    // Test Execution Part 2: Next step should kill
    try {
      pet.step(); // The step that should cause death
      fail("Pet should have died on the last step");
    } catch (PetDeathException e) {
      // Expected
      assertFalse("Pet should be dead", pet.isAlive());
    }
  }


  // --- Neglect Counter Tests ---

  @Test
  public void testNeglectCounterDoesNotIncrement() {
    // Setup: Ensure all needs are high
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    assertTrue("Initial hunger should be high", pet.getHealth().getHunger() >= LOW_NEED);

    // Test Execution: Step MAX_NEGLECT_STEPS_BEFORE_DEATH times
    try {
      for (int i = 0; i < MAX_NEGLECT_STEPS_BEFORE_DEATH; i++) {
        pet.step();
        // No need to interact, reflection ensured high start
      }
    } catch (PetDeathException e) {
      fail("Pet died unexpectedly from neglect when needs started high. Needs: "
          + pet.getHealth() + " Cause: " + e.getMessage());
    }

    // Assertions
    assertTrue("Pet should still be alive", pet.isAlive());
    assertNull("No neglect warning expected", pet.getCurrentWarning());
  }

  @Test
  public void testNeglectCounterResetOnInteract() {
    // Setup: Lower one need (Hunger), keep others high
    setPrivateField(pet, "hunger", LOW_NEED - 1); // i.e., 29
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    // Step twice to increment counter
    try {
      pet.step(); // Counter becomes 1 after this step
      pet.step(); // Counter becomes 2 after this step
    } catch (PetDeathException e) {
      fail("Pet died during setup steps");
    }

    assertEquals("Neglect counter should be 2 after two steps",
        Integer.valueOf(2), pet.getNeglectCounters().get(Need.HUNGER));

    // Interact with the neglected need (Hunger)
    try {
      pet.interactWith(Action.FEED);
    } catch (PetRefusalException r) {
      fail("Interaction refused unexpectedly");
    }

    assertEquals("Neglect counter should reset to 0 after interaction",
        Integer.valueOf(0), pet.getNeglectCounters().get(Need.HUNGER));
  }

  @Test
  public void testNeglectResetIsSpecific() {
    // Setup: Lower two needs (Hunger, Hygiene), keep others high
    setPrivateField(pet, "hunger", LOW_NEED - 1);
    setPrivateField(pet, "hygiene", LOW_NEED - 1);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    // Step once to increment both counters
    try {
      pet.step(); // Both counters should be 1 after this
    } catch (PetDeathException e) {
      fail("Pet died during setup step");
    }

    assertEquals("Neglect counter should be 1 after one step",
        Integer.valueOf(1), pet.getNeglectCounters().get(Need.HUNGER));
    assertEquals("Neglect counter should be 1 after one step",
        Integer.valueOf(1), pet.getNeglectCounters().get(Need.HYGIENE));

    // Interact with hunger ONLY
    try {
      pet.interactWith(Action.FEED);
    } catch (PetRefusalException r) {
      fail("Interaction refused unexpectedly");
    }

    // Test Execution: Step until hygiene neglect causes death
    PetDeathException caughtException = null;
    try {
      // Hygiene counter is 1. Need MAX_NEGLECT_STEPS_BEFORE_DEATH - 1 more steps.
      for (int i = 1; i < MAX_NEGLECT_STEPS_BEFORE_DEATH; i++) {
        assertTrue("Pet died prematurely at step " + i, pet.isAlive());
        pet.step(); // Step the pet

        // Check warning for HYGIENE on the step *before* final death step
        if (i == MAX_NEGLECT_STEPS_BEFORE_DEATH - 2) {
          String warning = pet.getCurrentWarning();
          assertNotNull("Hygiene warning expected", warning);
          assertTrue("Warning should be for HYGIENE", warning.contains(Need.HYGIENE.name()));
          // Ensure hunger didn't trigger warning
          assertFalse("Warning should NOT be for HUNGER", warning.contains(Need.HUNGER.name()));
        }
      }
      fail("PetDeathException expected for HYGIENE neglect");
    } catch (PetDeathException e) {
      caughtException = e;
    }

    // Assertions
    assertNotNull("PetDeathException should have been caught", caughtException);
    assertFalse("Pet should be dead from hygiene neglect", pet.isAlive());
    assertTrue("Exception message should mention HYGIENE",
        caughtException.getMessage().contains(Need.HYGIENE.name().toLowerCase()));
    assertFalse("Exception message should NOT mention HUNGER",
        caughtException.getMessage().contains(Need.HUNGER.name().toLowerCase()));
  }

  // --- Mood, Interaction, and Effectiveness Tests ---

  // Helper to setup and run interaction tests more cleanly using Reflection
  private void testInteraction(MoodEnum mood, Action action, Need targetNeed,
                               int expectedEffectiveness, boolean needStartsLow) {
    setUp(); // Reset pet state
    pet.setMood(mood); // Set desired mood
    assertEquals("Mood setup failed", mood, pet.getMood());

    // Setup initial need state using Reflection
    if (needStartsLow) {
      // Set target need low, others high
      setPrivateField(pet, targetNeed.name().toLowerCase(), LOW_NEED - 1); // i.e., 29
      for (Need n : Need.values()) {
        if (n != targetNeed) {
          setPrivateField(pet, n.name().toLowerCase(), MAX_VALUE);
        }
      }
    } else {
      // Set target need high (but not necessarily max), others high
      setPrivateField(pet, targetNeed.name().toLowerCase(),
          LOW_NEED + 10); // Ensure comfortably above LOW_NEED
      for (Need n : Need.values()) {
        if (n != targetNeed) {
          setPrivateField(pet, n.name().toLowerCase(), MAX_VALUE);
        }
      }
    }

    int initialValue = getNeedValue(pet.getHealth(), targetNeed);
    assertTrue("Need setup condition check failed",
        needStartsLow ? initialValue < LOW_NEED : initialValue >= LOW_NEED);
    assertTrue("Pet should be alive at start of interaction test", pet.isAlive());

    // Perform the interaction
    try {
      pet.interactWith(action);
    } catch (PetRefusalException r) {
      fail("Interaction refused unexpectedly during test: " + r.getMessage());
    } catch (IllegalStateException s) {
      fail("IllegalStateException during interactWith: " + s.getMessage());
    }

    // Check effectiveness
    int expectedValue = Math.min(MAX_VALUE,
        Math.max(MIN_VALUE, initialValue + expectedEffectiveness));
    assertEquals("Interaction effectiveness mismatch for "
        + action + " in " + mood + " (low=" + needStartsLow + ")",
        expectedValue, getNeedValue(pet.getHealth(), targetNeed));

    // Check pet is still alive (interaction shouldn't kill directly)
    assertTrue("Pet should still be alive after interaction", pet.isAlive());
  }

  // Helper to get need value using enum (assumes method exists in HealthStatus or Pet)
  // (Keep this helper as it was)
  private int getNeedValue(HealthStatus status, Need need) {
    switch (need) {
      case HUNGER: return status.getHunger();
      case HYGIENE: return status.getHygiene();
      case SOCIAL: return status.getSocial();
      case SLEEP: return status.getSleep();
      default: throw new IllegalArgumentException("Unknown need");
    }
  }

  // --- Happy Mood Interactions ---
  @Test
  public void testHappyInteractionNormalEffectiveness() {
    testInteraction(MoodEnum.HAPPY, Action.FEED, Need.HUNGER,
        HappyMood.NORMAL_EFFECTIVENESS, false);
    testInteraction(MoodEnum.HAPPY, Action.CLEAN, Need.HYGIENE,
        HappyMood.NORMAL_EFFECTIVENESS, false);
    testInteraction(MoodEnum.HAPPY, Action.PLAY, Need.SOCIAL,
        HappyMood.NORMAL_EFFECTIVENESS, false);
    testInteraction(MoodEnum.HAPPY, Action.SLEEP, Need.SLEEP,
        HappyMood.NORMAL_EFFECTIVENESS, false);
  }

  @Test
  public void testHappyInteractionBoostedEffectiveness() {
    testInteraction(MoodEnum.HAPPY, Action.FEED, Need.HUNGER,
        HappyMood.BOOSTED_EFFECTIVENESS, true);
    testInteraction(MoodEnum.HAPPY, Action.CLEAN, Need.HYGIENE,
        HappyMood.BOOSTED_EFFECTIVENESS, true);
    testInteraction(MoodEnum.HAPPY, Action.PLAY, Need.SOCIAL,
        HappyMood.BOOSTED_EFFECTIVENESS, true);
    testInteraction(MoodEnum.HAPPY, Action.SLEEP, Need.SLEEP,
        HappyMood.BOOSTED_EFFECTIVENESS, true);
  }

  @Test
  public void testHappyPlaySideEffect() {
    assertEquals(MoodEnum.HAPPY, pet.getMood());
    int initialSleep = pet.getHealth().getSleep();
    int initialSocial = pet.getHealth().getSocial();
    // Assume social > LOW_NEED
    int expectedSocialEffect = HappyMood.NORMAL_EFFECTIVENESS;

    try {
      pet.interactWith(Action.PLAY);
    } catch (PetRefusalException r) {
      fail("Interaction refused unexpectedly");
    }


    assertEquals("Social should increase normally",
        Math.min(MAX_VALUE, initialSocial + expectedSocialEffect), pet.getHealth().getSocial());
    assertEquals("Sleep should decrease due to side effect",
        Math.max(MIN_VALUE, initialSleep + HappyMood.PLAY_TIREDNESS_SIDE_EFFECT),
        pet.getHealth().getSleep());
  }

  // --- Sad Mood Interactions ---
  @Test
  public void testSadInteractionVariedEffectiveness() {
    testInteraction(MoodEnum.SAD, Action.FEED, Need.HUNGER,
        SadMood.FEED_EFFECTIVENESS, false);
    testInteraction(MoodEnum.SAD, Action.CLEAN, Need.HYGIENE,
        SadMood.CLEAN_EFFECTIVENESS, false);
    testInteraction(MoodEnum.SAD, Action.PLAY, Need.SOCIAL,
        SadMood.PLAY_SLEEP_EFFECTIVENESS, false);
    testInteraction(MoodEnum.SAD, Action.SLEEP, Need.SLEEP,
        SadMood.PLAY_SLEEP_EFFECTIVENESS, false);
  }

  @Test
  public void testSadInteractionBoostedEffectiveness() {
    testInteraction(MoodEnum.SAD, Action.FEED, Need.HUNGER,
        SadMood.BOOSTED_EFFECTIVENESS_FROM_NORMAL, true);
    testInteraction(MoodEnum.SAD, Action.CLEAN, Need.HYGIENE,
        SadMood.BOOSTED_EFFECTIVENESS_FROM_INEFFECTIVE, true);
    testInteraction(MoodEnum.SAD, Action.PLAY, Need.SOCIAL,
        SadMood.BOOSTED_EFFECTIVENESS_FROM_REDUCED, true);
    testInteraction(MoodEnum.SAD, Action.SLEEP, Need.SLEEP,
        SadMood.BOOSTED_EFFECTIVENESS_FROM_REDUCED, true);
  }

  @Test
  public void testSadPlaySideEffect() {
    setUp(); // Reset
    pet.setMood(MoodEnum.SAD);
    // Setup: ensure sleep and social are high using reflection
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    int initialSleep = pet.getHealth().getSleep();
    int initialSocial = pet.getHealth().getSocial();
    int expectedSocialEffect = SadMood.PLAY_SLEEP_EFFECTIVENESS; // Assuming high need

    try {
      pet.interactWith(Action.PLAY);
    } catch (PetRefusalException r) {
      fail("Interaction refused unexpectedly");
    }

    assertEquals("Social should increase by sad rate",
        Math.min(MAX_VALUE, initialSocial + expectedSocialEffect), pet.getHealth().getSocial());
    assertEquals("Sleep should decrease by larger sad side effect",
        Math.max(MIN_VALUE, initialSleep + SadMood.PLAY_TIREDNESS_SIDE_EFFECT),
        pet.getHealth().getSleep());
    assertTrue("Pet should be alive", pet.isAlive());
  }

  // --- Mood Transitions ---
  @Test
  public void testMoodChangeHappyToSad() {
    setUp();
    assertEquals(MoodEnum.HAPPY, pet.getMood());
    // Setup: Set two needs just below MOOD_CHECK, others high
    setPrivateField(pet, "hunger", MOOD_CHECK - 1);
    setPrivateField(pet, "hygiene", MOOD_CHECK - 1);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    assertEquals("Mood should still be HAPPY before step", MoodEnum.HAPPY, pet.getMood());

    try {
      pet.step(); // This step should trigger the mood check
    } catch (PetDeathException e) {
      fail("Pet died during mood change test");
    }

    assertEquals("Mood should change to SAD", MoodEnum.SAD, pet.getMood());
  }

  @Test
  public void testMoodChangeSadToHappy() {
    setUp(); // Ensure clean pet state

    // Setup: Set mood SAD, set all needs just below MOOD_CHECK
    pet.setMood(MoodEnum.SAD);
    setPrivateField(pet, "hunger", MOOD_CHECK - 1);  // 39
    setPrivateField(pet, "hygiene", MOOD_CHECK - 1); // 39
    setPrivateField(pet, "social", MOOD_CHECK - 1);  // 39
    setPrivateField(pet, "sleep", MOOD_CHECK - 1);   // 39
    assertEquals("Pet should be SAD", MoodEnum.SAD, pet.getMood());

    // Action: Interact to raise ALL needs >= MOOD_CHECK (40)
    try {
      // Interact with needs without side effects first
      // Normal SAD effectiveness applies (needs are 39, not < LOW_NEED=30)
      pet.interactWith(Action.FEED);  // Hunger: 39 + 15 = 54. OK.
      pet.interactWith(Action.CLEAN); // Hygiene: 39 + 3 = 42. OK.
      // Current Sleep is 39.

      // Now interact with PLAY (affects Social and Sleep)
      pet.interactWith(Action.PLAY);  // Social: 39 + 8 = 47. OK.
      // Sleep: 39 - 8 = 31. NOT OK.

      // Now interact with SLEEP. Current sleep is 31.
      // Is 31 < LOW_NEED(30)? No. Normal SAD effectiveness (+8) applies.
      pet.interactWith(Action.SLEEP); // Sleep: 31 + 8 = 39. STILL NOT >= 40.

    } catch (PetRefusalException r) {
      fail("Setup failed: interaction refused - " + r.getMessage());
    }

    // Assertions before the final interaction
    assertTrue("Hunger should be >= MOOD_CHECK", pet.getHealth().getHunger() >= MOOD_CHECK);
    assertTrue("Hygiene should be >= MOOD_CHECK", pet.getHealth().getHygiene() >= MOOD_CHECK);
    assertTrue("Social should be >= MOOD_CHECK", pet.getHealth().getSocial() >= MOOD_CHECK);
    assertTrue("Sleep should be >= MOOD_CHECK after correction",
        pet.getHealth().getSleep() < MOOD_CHECK);
    assertEquals("Mood should still be SAD before step", MoodEnum.SAD, pet.getMood());

    // Interact with SLEEP AGAIN to ensure it crosses the threshold
    // Current sleep is 39. Normal SAD effectiveness (+8) applies.
    pet.interactWith(Action.SLEEP); // Sleep: 39 + 8 = 47. OK now.

    // Final Assertion
    assertEquals("Mood should change to HAPPY", MoodEnum.HAPPY, pet.getMood());
  }

  // --- Exhaustion and Refusal ---

  @Test(expected = PetRefusalException.class)
  public void testExhaustedRefusalFeed() {
    // Setup: Make pet exhausted
    setPrivateField(pet, "sleep", MIN_VALUE);
    setPrivateField(pet, "isExhausted", true); // Manually set flag if step isn't called
    // Ensure other needs are high
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);

    assertTrue(pet.isExhausted());
    // pet.getCurrentWarning(); // Warning might not be set if step wasn't called

    pet.interactWith(Action.FEED); // Should throw
  }

  @Test(expected = PetRefusalException.class)
  public void testExhaustedRefusalPlay() {
    setPrivateField(pet, "sleep", MIN_VALUE);
    setPrivateField(pet, "isExhausted", true);
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    assertTrue(pet.isExhausted());
    pet.interactWith(Action.PLAY); // Should throw
  }

  @Test(expected = PetRefusalException.class)
  public void testExhaustedRefusalClean() {
    setPrivateField(pet, "sleep", MIN_VALUE);
    setPrivateField(pet, "isExhausted", true);
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    assertTrue(pet.isExhausted());
    pet.interactWith(Action.CLEAN); // Should throw
  }

  @Test
  public void testExhaustedSleepAccepted() {
    // Setup: Make pet exhausted
    setPrivateField(pet, "sleep", MIN_VALUE);
    setPrivateField(pet, "isExhausted", true); // Set flag directly
    // Set others high
    setPrivateField(pet, "hunger", MAX_VALUE);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);

    assertTrue("Pet should be exhausted", pet.isExhausted());
    assertEquals("Sleep should be MIN_VALUE", MIN_VALUE, pet.getHealth().getSleep());

    // Interact with SLEEP
    try {
      pet.interactWith(Action.SLEEP);
    } catch (PetRefusalException r) {
      fail("SLEEP action should be accepted when exhausted");
    }

    assertEquals("Sleep should increase by Exhaustion effectiveness",
        MIN_VALUE + Exhaustion.SLEEP_ACTION_EFFECTIVENESS, pet.getHealth().getSleep());
    assertFalse("Pet should not be exhausted after sleeping",
        pet.isExhausted()); // Check if interactWith updated the flag
    assertNull("No refusal warning should be present", pet.getCurrentWarning());
  }

  @Test
  public void testInteractionClampsAtMax() {
    // Setup: Set hunger close to MAX_VALUE
    setPrivateField(pet, "hunger", MAX_VALUE - 5);
    setPrivateField(pet, "hygiene", MAX_VALUE);
    setPrivateField(pet, "social", MAX_VALUE);
    setPrivateField(pet, "sleep", MAX_VALUE);

    assertEquals(MAX_VALUE - 5, pet.getHealth().getHunger());

    try {
      pet.interactWith(Action.FEED); // Should add NORMAL_EFFECTIVENESS (e.g., 15)
    } catch (PetRefusalException r) {
      fail("Interaction refused unexpectedly");
    }

    assertEquals("Hunger should be clamped at MAX_VALUE", MAX_VALUE, pet.getHealth().getHunger());
  }
}