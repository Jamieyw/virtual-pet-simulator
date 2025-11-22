import controller.PetController;
import model.PetInterface;
import view.PetView;

/**
 * Main class for the MVC pattern implementation.
 */
public class MainForMvc {
  /**
   * Main method to run the MVC application.
   *
   * @param args Command line arguments (not used).
   */
  public static void main(String[] args) {
    // Create the View
    PetView petView = new PetView();

    // Create the Controller
    PetController petController = new PetController();

    // Create the Model (initially null, created by controller after user input)
    PetInterface petModel = null; // Controller will create this

    // Initialize the controller with the (initially null) model and the view
    // The controller will create the model instance later.
    petController.initialize(petModel, petView);

    // Set the view to be visible
    petView.setVisible(true);
  }
}
