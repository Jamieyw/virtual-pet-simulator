package model;

/**
 * Factory class for creating MoodBehavior objects.
 */
public class MoodBehaviorFactory {
  /**
   * Creates a MoodBehavior object based on the given mood.
   *
   * @param mood The mood for which to create a MoodBehavior object.
   * @return A MoodBehavior object corresponding to the given mood.
   * @throws IllegalArgumentException If the given mood is invalid.
   */
  public static MoodBehavior createBehavior(MoodEnum mood) throws IllegalArgumentException {
    return switch (mood) {
      case HAPPY -> new HappyMoodBehavior();
      case SAD -> new SadMoodBehavior();
      default -> throw new IllegalArgumentException("Invalid mood: " + mood);
    };
  }
}
