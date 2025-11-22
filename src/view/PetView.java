package view;

import controller.PetController; // Import the controller
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import model.Action;
import model.HealthStatus;
import model.MoodEnum;
import model.Need;
import model.PetConfig; // Needed for MAX_VALUE
import model.PetType;

/**
 * The PetView class represents the graphical user interface for the Virtual Pet application.
 * It extends JFrame and contains components to display the pet's health status, mood, and image,
 * as well as buttons for interacting with the pet.
 */
public class PetView extends JFrame {

  private static final String SELECTION_PANEL = "SelectionPanel";
  private static final String GAME_PANEL = "GamePanel";

  private PetController controller;  // Store the controller reference

  private JPanel mainPanel;  // Panel to switch between selection and game
  private CardLayout cardLayout;  // To switch panels

  // Pet Selection Screen Components
  private JPanel selectionPanel;
  private JLabel petSelectionImageLabel;
  private JLabel selectionPromptLabel;
  private JPanel selectionButtonPanel;

  // Game Interface Components
  private JPanel gamePanel;

  // Left Panel (Pet Info)
  private JPanel leftPanel;
  private JLabel petNameLabel;
  private JLabel petImageLabel;
  private JTextArea statusLabel;

  // Right Panel (Needs & Actions)
  private JPanel rightPanel;

  private JPanel needsPanel;
  private Map<Need, JProgressBar> needBars;
  private Map<Need, JLabel> needLabels;

  private JPanel actionPanel;
  private JButton feedButton;
  private JButton cleanButton;
  private JButton playButton;
  private JButton sleepButton;
  private JButton stepButton;

  /**
   * Constructor for the PetView class.
   * Initializes the JFrame and sets up the layout and components.
   */
  public PetView() {
    setTitle("Virtual Pet Game");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(800, 600);
    setLocationRelativeTo(null); // Center the window

    // The mainPanel will act as a container for different panels
    // (e.g., selectionPanel and gamePanel) that can be switched dynamically using the CardLayout.
    cardLayout = new CardLayout();
    mainPanel = new JPanel(cardLayout);

    createPetSelectionPanel();
    createGamePanel();  // Create game panel but don't show it yet

    // Second Parameter (SELECTION_PANEL): This is a String identifier used by the CardLayout to
    // reference the panel. It allows you to switch to this panel later using
    // cardLayout.show(mainPanel, SELECTION_PANEL).
    mainPanel.add(selectionPanel, SELECTION_PANEL);
    mainPanel.add(gamePanel, GAME_PANEL);

    // Add the main panel to the JFrame
    add(mainPanel);

    // Show the selection panel initially
    cardLayout.show(mainPanel, SELECTION_PANEL);
  }

  /**
   * Method to link view actions to controller logic.
   *
   * @param controller The PetController instance that handles user interactions.
   */
  public void addFeature(PetController controller) {
    this.controller = controller;

    // Add action listeners for Pet Selection Buttons (done in createPetSelectionPanel)

    // Add action listeners for Game Interaction Buttons
    feedButton.addActionListener(e -> controller.handleInteraction(Action.FEED));
    cleanButton.addActionListener(e -> controller.handleInteraction(Action.CLEAN));
    playButton.addActionListener(e -> controller.handleInteraction(Action.PLAY));
    sleepButton.addActionListener(e -> controller.handleInteraction(Action.SLEEP));
    stepButton.addActionListener(e -> controller.handleStep());
  }

  /**
   * Loads an image from the resources directory.
   *
   * @param imagePath The path of the image relative to the resources directory.
   * @return An ImageIcon containing the loaded image, or null if the image couldn't be loaded.
   */
  private ImageIcon loadImageResource(String imagePath) {
    try {
      // Use Class.getResourceAsStream to load resources from the classpath
      InputStream imageStream = getClass().getResourceAsStream("/images/" + imagePath);
      if (imageStream == null) {
        System.err.println("Image not found: " + imagePath);
        return null;
      }

      return new ImageIcon(ImageIO.read(imageStream));
    } catch (IOException e) {
      System.err.println("Error loading image " + imagePath + ": " + e.getMessage());
      return null;
    }
  }

  /**
   * Method to create the pet selection panel before the game starts.
   */
  public void createPetSelectionPanel() {
    selectionPanel = new JPanel(new BorderLayout(10, 10));  // Use BorderLayout
    selectionPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));  // Add padding

    // 1. Reminder Lable
    selectionPromptLabel = new JLabel("Choose your pet avatar", SwingConstants.CENTER);
    selectionPromptLabel.setFont(new Font("Helvetica", Font.BOLD, 24));
    selectionPanel.add(selectionPromptLabel, BorderLayout.NORTH);

    // 2. One big picture (pets.png)
    petSelectionImageLabel = new JLabel();
    petSelectionImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
    ImageIcon icon = loadImageResource("pets.png");
    if (icon != null) {
      Image img = icon.getImage().getScaledInstance(600, 400, Image.SCALE_SMOOTH);
      petSelectionImageLabel.setIcon(new ImageIcon(img));
    } else {
      // Display error message in the label
      petSelectionImageLabel.setText("Image not found: pets.png");
    }
    selectionPanel.add(petSelectionImageLabel, BorderLayout.CENTER);

    // 3. Pet Selection Buttons
    // Use FlowLayout for buttons
    selectionButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
    for (PetType petType : PetType.values()) {
      JButton button = new JButton(petType.getDisplayName());
      button.setPreferredSize(new Dimension(150, 40));
      button.setFont(new Font("Helvetica", Font.PLAIN, 16));
      // Add listener
      button.addActionListener(e -> showNamePrompt(petType));
      selectionButtonPanel.add(button);
    }
    selectionPanel.add(selectionButtonPanel, BorderLayout.SOUTH);
  }

  // 4. Naming Pop-up and transition
  private void showNamePrompt(PetType selectedType) {
    String defaultName = selectedType.getDisplayName();
    String name = (String) JOptionPane.showInputDialog(
        this,
        "Enter a name for your pet:",
        "Name Your Pet",
        JOptionPane.PLAIN_MESSAGE,
        null,
        null,
        defaultName
    );

    if (name != null && !name.trim().isEmpty()) {
      // User entered a name and clicked OK
      if (controller != null) {
        controller.handleNameInput(selectedType, name.trim());  // Inform controller
        cardLayout.show(mainPanel, GAME_PANEL);  // Switch to game panel
      } else {
        System.err.println("Controller not set in View!");
      }
    } // If name is null or empty, user clicked Cancel or entered nothing, so do nothing.
  }

  /**
   * Creates the virtual pet game panel.
   */
  private void createGamePanel() {
    gamePanel = new JPanel(new BorderLayout(10, 10));
    gamePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    // --- Left Panel: Pet Info ---
    leftPanel = new JPanel();
    leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));  // Vertical layout
    leftPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Pet Info"),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));
    leftPanel.setPreferredSize(new Dimension(300, 0));

    petNameLabel = new JLabel("Pet Name: ");
    petNameLabel.setFont(new Font("Helvetica", Font.BOLD, 18));
    petNameLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Center horizontally

    petImageLabel = new JLabel(); // Placeholder for image
    petImageLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // Center horizontally
    petImageLabel.setPreferredSize(new Dimension(250, 250)); // Preferred size for image
    petImageLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY)); // Optional border
    petImageLabel.setHorizontalAlignment(SwingConstants.CENTER);
    petImageLabel.setVerticalAlignment(SwingConstants.CENTER);
    petImageLabel.setText("No pet selected"); // Initial text

    // Status Area for warnings/errors (Using JTextArea for Wrapping)
    statusLabel = new JTextArea("Status: No Warning");
    statusLabel.setLineWrap(true);         // Enable line wrapping
    statusLabel.setWrapStyleWord(true);    // Wrap whole words
    statusLabel.setEditable(false);        // Make it read-only
    statusLabel.setFocusable(false);       // Prevent it from getting focus
    statusLabel.setFont(UIManager.getFont("Label.font")); // Use standard label font
    statusLabel.setForeground(Color.BLUE); // Set text color
    statusLabel.setBackground(UIManager.getColor("Label.background")); // Match label background
    statusLabel.setBorder(BorderFactory.createLoweredBevelBorder()); // Keep the border
    // Set a maximum height to allow for multiple lines but prevent excessive growth.
    statusLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

    leftPanel.add(petNameLabel);
    leftPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Spacer
    leftPanel.add(petImageLabel);
    leftPanel.add(Box.createRigidArea(new Dimension(0, 15))); // Increased Spacer above status label
    leftPanel.add(statusLabel);
    leftPanel.add(Box.createVerticalGlue()); // Pushes components up

    gamePanel.add(leftPanel, BorderLayout.WEST);


    // --- Right Panel: Needs and Actions ---
    rightPanel = new JPanel(new BorderLayout(10, 10));

    // --- Needs Panel ---
    needsPanel = new JPanel();
    // Use GridBagLayout for more control over component placement
    needsPanel.setLayout(new GridBagLayout());
    needsPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Needs"),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));
    // specify how a component should be laid out within a GridBagLayout
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);  // Padding (or margins) around components
    gbc.fill = GridBagConstraints.HORIZONTAL;  // Make components fill horizontally
    gbc.weightx = 1.0;  // Allow horizontal expansion

    needBars = new EnumMap<>(Need.class);
    needLabels = new EnumMap<>(Need.class);
    int gridy = 0; // Row counter

    for (Need need : Need.values()) {  //
      // Label for the need name (e.g., "Hunger:")
      JLabel nameLabel = new JLabel(need.name() + ":");
      // The text in the label is aligned to the right.
      nameLabel.setHorizontalAlignment(SwingConstants.RIGHT);
      gbc.gridx = 0; // Places the label in the first column.
      gbc.gridy = gridy; // Places the label in the current row (gridy is a counter for rows).
      gbc.gridwidth = 1; // The label spans only one cell.
      gbc.anchor = GridBagConstraints.EAST; // Aligns the label to the right within its cell.
      // Allocates less horizontal space to the label compared to other components.
      gbc.weightx = 0.2;
      // Add nameLable to needsPanel to the needsPanel using the specified layout constraints (gbc).
      needsPanel.add(nameLabel, gbc);

      // Progress Bar
      JProgressBar bar = new JProgressBar(PetConfig.Thresholds.MIN_VALUE,
          PetConfig.Thresholds.MAX_VALUE);
      // Enables the progress bar to display a string (e.g., percentage or value) on top of the bar
      bar.setStringPainted(true);
      bar.setValue(PetConfig.Thresholds.MAX_VALUE); // Start full
      // Store the progress bar in the needBars map, with the need (an enum) as the key.
      // This allows the program to update the progress bar later based on the pet's status.
      needBars.put(need, bar);
      gbc.gridx = 1; // Column 1
      gbc.gridy = gridy; // Current row
      gbc.gridwidth = 1; // Takes 1 cell
      gbc.anchor = GridBagConstraints.CENTER;  // Centers the progress bar within its cell
      gbc.weightx = 0.6; // Main space for progress bar
      needsPanel.add(bar, gbc);

      // Label for current/total value (e.g., "100/100")
      JLabel valueLabel = new JLabel(String.format("%d/%d",
          PetConfig.Thresholds.MAX_VALUE, PetConfig.Thresholds.MAX_VALUE));
      valueLabel.setHorizontalAlignment(SwingConstants.LEFT);
      needLabels.put(need, valueLabel);
      gbc.gridx = 2; // Column 2
      gbc.gridy = gridy; // Current row
      gbc.gridwidth = 1; // Takes 1 cell
      gbc.anchor = GridBagConstraints.WEST; // Align left
      gbc.weightx = 0.2; // Give less space to value label
      needsPanel.add(valueLabel, gbc);


      gridy++; // Move to the next row
    }
    rightPanel.add(needsPanel, BorderLayout.CENTER);

    // --- Action Panel ---
    actionPanel = new JPanel(new GridBagLayout());
    actionPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Actions"),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    feedButton = new JButton("Feed");
    cleanButton = new JButton("Clean");
    playButton = new JButton("Play");
    sleepButton = new JButton("Sleep");
    stepButton = new JButton("Step Time");


    // GridBagConstraints for the action panel
    GridBagConstraints gbcAction = new GridBagConstraints();
    gbcAction.insets = new Insets(5, 5, 5, 5); // Padding around buttons
    gbcAction.fill = GridBagConstraints.HORIZONTAL; // Make buttons expand horizontally
    gbcAction.weightx = 1.0; // Give equal horizontal weight to buttons in the row

    // Row 0: Interaction Buttons (Feed, Clean, Play, Sleep)
    gbcAction.gridy = 0;
    gbcAction.gridx = 0;
    actionPanel.add(feedButton, gbcAction);

    gbcAction.gridx = 1;
    actionPanel.add(cleanButton, gbcAction);

    gbcAction.gridx = 2;
    actionPanel.add(playButton, gbcAction);

    gbcAction.gridx = 3;
    actionPanel.add(sleepButton, gbcAction);

    // Row 1: Step Button (spans the whole row)
    gbcAction.gridy = 1;
    gbcAction.gridx = 0;
    gbcAction.gridwidth = 4; // Make Step button span 4 columns
    actionPanel.add(stepButton, gbcAction);

    rightPanel.add(actionPanel, BorderLayout.SOUTH);
    gamePanel.add(rightPanel, BorderLayout.CENTER);
  }

  // --- View Update Methods ---

  /**
   * Updates the pet's displayed name and image based on model data.
   * @param name The pet's name.
   * @param type The pet's type.
   * @param mood The pet's current mood.
   * @param isExhausted Whether the pet is exhausted.
   */
  public void updatePetDisplay(String name, PetType type, MoodEnum mood, boolean isExhausted) {
    petNameLabel.setText(name);
    ImageIcon icon = getPetImage(type, mood);  // Load the original image icon

    if (icon != null) {
      int originalWidth = icon.getIconWidth();  // Get original image width
      int originalHeight = icon.getIconHeight(); // Get original image height

      // Define the target bounds (the size of the JLabel area)
      int boundsWidth = 250; // Target width from setPreferredSize
      int boundsHeight = 250; // Target height from setPreferredSize

      // Calculate the scaling ratios for width and height
      double widthRatio = (double) boundsWidth / originalWidth;
      double heightRatio = (double) boundsHeight / originalHeight;

      // Use the smaller ratio to ensure the image fits entirely within the bounds
      double scaleRatio = Math.min(widthRatio, heightRatio);

      // Calculate the new dimensions based on the scaling ratio
      int newWidth = (int) (originalWidth * scaleRatio);
      int newHeight = (int) (originalHeight * scaleRatio);

      // Scale the image using the calculated dimensions preserving aspect ratio
      Image img = icon.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);

      if (img != null) {
        petImageLabel.setIcon(new ImageIcon(img));
        petImageLabel.setText(null); // Remove text if image loads
      } else {
        petImageLabel.setText("Error resizing image");
        petImageLabel.setIcon(null);
      }

    } else {
      petImageLabel.setText(type.getDisplayName() + " (" + mood + ")"); // Fallback text
      petImageLabel.setIcon(null); // Remove icon if image not found
    }

    gamePanel.revalidate();  // Revalidate the layout
    gamePanel.repaint();  // Repaint the panel to reflect changes
  }

  /**
   * Loads the appropriate pet image based on type, mood, and potentially action.
   *
   * @param type The pet's type.
   * @param mood The pet's mood.
   * @return ImageIcon or null if not found.
   */
  private ImageIcon getPetImage(PetType type, MoodEnum mood) {
    String fileName = type.getDisplayName() + "_" + mood + ".png";
    return loadImageResource(fileName);
  }


  /**
   * Updates the need progress bars and labels based on the pet's health status.
   * @param status The HealthStatus object from the model.
   */
  public void updateNeedsDisplay(HealthStatus status) {
    if (status == null) {
      return;
    }

    updateNeedBar(Need.HUNGER, status.getHunger());
    updateNeedBar(Need.HYGIENE, status.getHygiene());
    updateNeedBar(Need.SOCIAL, status.getSocial());
    updateNeedBar(Need.SLEEP, status.getSleep());

    needsPanel.revalidate();
    needsPanel.repaint();
  }

  /**
   * Updates the progress bar and label for a specific need.
   * @param need The Need enum value.
   * @param value The current value of the need.
   */
  private void updateNeedBar(Need need, int value) {
    JProgressBar bar = needBars.get(need);
    JLabel label = needLabels.get(need);
    if (bar != null && label != null) {
      bar.setValue(value);
      // Update the text label as well
      label.setText(String.format("%d/%d", value, PetConfig.Thresholds.MAX_VALUE));

      // Optional: Change color based on value
      if (value < PetConfig.Thresholds.LOW_NEED) {
        bar.setForeground(Color.RED);
      } else if (value < PetConfig.Thresholds.MOOD_CHECK) {
        bar.setForeground(Color.ORANGE);
      } else {
        bar.setForeground(Color.GREEN); // Or default color
      }
    }
  }

  /**
   * Displays a warning or status message to the user.
   * @param message The message to display. If null or empty, shows "Status: No Warning".
   * @param isError If true, displays the message in red.
   */
  public void displayWarning(String message, boolean isError) {
    if (message == null || message.trim().isEmpty()) {
      statusLabel.setText("Status: No Warning");
      statusLabel.setForeground(Color.BLUE);
    } else {
      statusLabel.setText("Status: " + message);
      // Red for errors, orange for warnings
      statusLabel.setForeground(isError ? Color.RED : Color.ORANGE);
    }
  }

  /**
   * Displays a final message (e.g., game over) in a dialog box.
   * Disables interaction buttons.
   * @param title The title of the dialog box.
   * @param message The message to display.
   */
  public void showGameOver(String title, String message) {
    JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    // Disable buttons
    feedButton.setEnabled(false);
    cleanButton.setEnabled(false);
    playButton.setEnabled(false);
    sleepButton.setEnabled(false);
    stepButton.setEnabled(false);
  }
}