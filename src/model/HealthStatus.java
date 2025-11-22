package model;

/**
 * Class that encapsulates the pet’s health-related data.
 */
public class HealthStatus {
  private final int hunger;
  private final int hygiene;
  private final int social;
  private final int sleep;

  /**
   * Constructor for the HealthStatus class.
   *
   * @param hunger The pet’s hunger level.
   * @param hygiene The pet’s hygiene level.
   * @param social The pet’s social level.
   * @param sleep The pet’s sleep level.
   */
  public HealthStatus(int hunger, int hygiene, int social, int sleep) {
    this.hunger = hunger;
    this.hygiene = hygiene;
    this.social = social;
    this.sleep = sleep;
  }

  /**
   * Returns the pet’s hunger level.
   *
   * @return The pet’s hunger level.
   */
  public int getHunger() {
    return hunger;
  }

  /**
   * Returns the pet’s hygiene level.
   *
   * @return The pet’s hygiene level.
   */
  public int getHygiene() {
    return hygiene;
  }

  /**
   * Returns the pet’s social level.
   *
   * @return The pet’s social level.
   */
  public int getSocial() {
    return social;
  }

  /**
   * Returns the pet’s sleep level.
   *
   * @return The pet’s sleep level.
   */
  public int getSleep() {
    return sleep;
  }

  /**
   * Returns a string representation of the HealthStatus object.
   *
   * @return A string representation of the HealthStatus object.
   */
  @Override
  public String toString() {
    return "HealthStatus{"
        + "hunger=" + hunger
        + ", hygiene=" + hygiene
        + ", social=" + social
        + ", sleep=" + sleep
        + '}';
  }
}
