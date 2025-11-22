package model;

/**
 * Represents the different types of avatars the pet can be.
 */
public enum PetType {
  COUNT_MEOWCULA("Count Meowcula"),  // A mischievous cat with tiny fangs and a little cape.
  GIRAFF("Giraff"),  // A giraffe whose neck extends comically long.
  HOOTSLY("Hootsly"),  // A bear with owl feathers, big eyes, and wings.
  ZOMBGUIN("Zombguin");  // A silly penguin walking clumsily, wrapped in bandages.

  private final String displayName;

  /**
   * Constructor for PetType enum.
   *
   * @param displayName The display name of the pet type.
   */
  PetType(String displayName) {
    this.displayName = displayName;
  }

  /**
   * Gets the display name of the pet type.
   *
   * @return The display name of the pet type.
   */
  public String getDisplayName() {
    return displayName;
  }

  /**
   * Gets a random pet type.
   *
   * @return A random pet type.
   */
  public static PetType getRandom() {
    PetType[] types = PetType.values();
    int randomIndex = (int) (Math.random() * types.length);
    return types[randomIndex];
  }
}
