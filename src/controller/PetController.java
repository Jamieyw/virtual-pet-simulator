package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.SwingUtilities; // For updating UI thread
import model.Action;
import model.HealthStatus;
import model.Pet;
import model.PetDeathException;
import model.PetInterface;
import model.PetRefusalException;
import model.PetType;
import view.PetView;

/**
 * Controller class for managing the interaction between the pet model and the view.
 */
public class PetController {
  private PetInterface model; // Use the interface
  private PetView view;

  // Constructor remains empty until model and view are set
  public PetController() { }

  /**
   * Initializes the controller with the model and view.
   * @param model The pet model to control.
   * @param view The view to update based on the model's state.
   */
  public void initialize(PetInterface model, PetView view) {
    this.model = model;
    this.view = view;

    // Pass the controller reference to the view
    this.view.addFeature(this);
  }


  /**
   * Handles the event when the user inputs a name for the pet.
   * This method is called when the user chooses a pet in the view.
   *
   * @param type The type of pet selected by the user.
   * @param name The name of the pet input by the user.
   */
  public void handleNameInput(PetType type, String name) {
    // Create the actual Pet model instance
    this.model = new Pet(name, type);
    System.out.println("Pet created: " + name + " (" + type + ")");
    updateView();
  }


  /**
   * Handles the interaction with the pet based on the action provided.
   * This method is called when the user interacts with the pet in the view.
   *
   * @param action The action to perform on the pet (e.g., feed, play).
   */
  public void handleInteraction(Action action) { //
    if (model == null) {
      return;
    }

    // Flag to track if we displayed a specific error message in a catch block
    boolean exceptionHandledWithMessage = false;

    try {
      // Attempt the interaction
      model.interactWith(action); // This might clear warnings in the model if successful
      System.out.println("Performed action: " + action);
      updateView(); // Update view after successful interaction

      // Note: A successful interaction might resolve a previous warning.
      // The checkAndDisplayWarnings in the finally block (if run) will handle reflecting this.

    } catch (PetRefusalException e) { //
      System.err.println("Interaction refused: " + e.getMessage());
      // Display the refusal message from the exception or the model's warning
      String warning = model.getCurrentWarning();
      view.displayWarning(warning != null ? warning : e.getMessage(), true); // Show as error
      exceptionHandledWithMessage = true; // Mark that we handled this with a specific message

    } catch (PetDeathException e) {
      System.err.println("Pet died during interaction: " + e.getMessage());
      handlePetDeath(e.getMessage());

    } catch (IllegalStateException e) {
      System.err.println("Illegal state during interaction: " + e.getMessage());
      // This might happen if trying to interact with a dead pet again
      handlePetDeath("The pet is no longer with us.");

    } catch (IllegalArgumentException e) {
      System.err.println("Invalid action argument: " + e.getMessage());
      view.displayWarning("Invalid action performed.", true);
      exceptionHandledWithMessage = true; // Mark that we handled this with a specific message

    } finally {
      // Only run the generic warning check IF we didn't already display
      // a specific error message in one of the catch blocks above.
      // This allows successful actions to clear old warnings, but keeps
      // specific error messages (like refusal) visible.
      if (!exceptionHandledWithMessage && model != null && model.isAlive()) {
        checkAndDisplayWarnings();
      }
    }
  }

  /**
   * Handles the step event for the pet.
   */
  public void handleStep() {
    if (model == null || !model.isAlive()) {
      return;
    }

    try {
      model.step();
      System.out.println("Advanced step for pet: " + model.getName());
      updateView(); // Update view after successful step
      // Check for warnings after the step and update
      checkAndDisplayWarnings();
    } catch (PetDeathException e) {
      System.err.println("Pet died during step: " + e.getMessage());
      handlePetDeath(e.getMessage());
    } catch (IllegalStateException e) {
      System.err.println("Illegal state during step: " + e.getMessage());
      handlePetDeath("The pet is no longer with us.");
    }
  }

  /**
   * Updates the view based on the current state of the model.
   */
  private void updateView() {
    if (model == null || view == null) {
      return;
    }

    // Use SwingUtilities.invokeLater to ensure UI updates happen on the Event Dispatch Thread
    SwingUtilities.invokeLater(() -> {
      HealthStatus health = model.getHealth();
      view.updatePetDisplay(model.getName(), model.getPetType(),
          model.getMood(), model.isExhausted());
      view.updateNeedsDisplay(health);
    });
  }

  /**
   * Checks the model for any warnings and displays them in the view.
   */
  private void checkAndDisplayWarnings() {
    if (model == null || view == null || !model.isAlive()) {
      return;
    }

    final String finalWarning = model.getCurrentWarning();

    SwingUtilities.invokeLater(() -> {
      if (finalWarning != null) {
        System.out.println("Model warning: " + finalWarning);
        view.displayWarning(finalWarning, false);
      } else {
        // If there was no new warning, clear the status bar
        view.displayWarning(null, false);
      }
    });
  }

  /**
   * Handles the event when the pet dies.
   * @param cause The cause of the pet's death.
   */
  private void handlePetDeath(String cause) {
    System.out.println("Handling Pet Death. Cause: " + cause);
    final String finalCause = cause;
    // The SwingUtilities.invokeLater ensures that the UI update happens on the
    // Event Dispatch Thread (EDT), which is necessary for thread safety in Swing applications.
    SwingUtilities.invokeLater(() -> {
      view.showGameOver("Game Over", "Oh no! "
          + model.getName() + " has passed away.\nCause: " + finalCause);
    });
  }
}