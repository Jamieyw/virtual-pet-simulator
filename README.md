# Virtual Pet Game

## About/Overview

This project simulates a virtual pet experience. The core idea is to take care of a digital pet by managing its basic needs: hunger, hygiene, social interaction, and sleep. The pet's state evolves over time, and its needs decrease gradually. Users interact with the pet through specific actions (feeding, cleaning, playing, putting to sleep) to replenish these needs. The pet has moods (Happy or Sad) which affect how quickly its needs deplete and how effective interactions are. If a pet's needs fall too low for too long (neglect) or if certain needs hit zero, the pet can become exhausted or even die. The goal is to keep the pet alive and happy through attentive care. The application provides both a graphical user interface (GUI) and a basic command-line interface (CLI) for interaction.

## List of Features

* **Pet Creation**: Users can choose a pet type and give it a name (GUI only).
* **Needs Simulation**: Tracks Hunger, Hygiene, Social, and Sleep levels from 0 to 100.
* **Mood System**: Pets can be Happy or Sad, influencing need decay rates and action effectiveness.
* **Interactions**:
    * Feed (increases Hunger)
    * Clean (increases Hygiene)
    * Play (increases Social, decreases Sleep)
    * Sleep (increases Sleep)
* **Time Progression**: A "step" function advances game time, decreasing pet needs.
* **Exhaustion**: If Sleep reaches zero, the pet becomes exhausted and refuses most interactions until it sleeps.
* **Neglect System**: If a need stays critically low (<30) for a set number of steps (5), the pet dies. Warnings are issued before death.
* **Death Conditions**: Pets can die from Hunger reaching zero or prolonged neglect of any need.
* **Multiple Pet Types**: Features several unique pet avatars (e.g., Count Meowcula, Giraff, Hootsly, Zombguin) with display names.
* **Configurable Balance**: Game parameters (decay rates, effectiveness, thresholds) are centrally managed in `PetConfig.java`.
* **Dual Interfaces**:
    * Graphical User Interface (GUI) using Java Swing (`PetView`, `PetController`, `MainForMvc`).
    * Command-Line Interface (CLI) for basic interaction (`MyPetModelMain`).
* **Unit Testing**: Includes tests for the core Pet model logic (`PetTest`).

## How To Run

### Running the JAR file

You can run the compiled JAR file from your terminal using the Java Runtime Environment (JRE). You need to specify the main class to run, depending on whether you want the GUI or the console version.

* **To run the GUI version:**
    ```bash
    java -jar path/to/Virtual\ Pet.jar
    ```
### Running from an IDE (e.g., IntelliJ IDEA)

If you are running the project directly from an IDE and find that resources like images are not loading correctly (especially for the GUI), ensure your `resources` folder (containing the `images` subfolder) is correctly configured:

* **For IntelliJ IDEA:**
    1.  In the Project, locate the folder named `resources` that contains image resources. 
    2.  Right-click on this `resources` folder.
    3.  Select "Mark Directory as" > "Resources Root".

This tells the IDE to include the contents of this folder in the classpath when running the application, allowing images and other resources to be found.

### Program Arguments

The application does not require any command-line arguments to start. Interactions are handled through the GUI.

## How to Use the Program

### Graphical Interface (GUI - using `MainForMvc`)

1.  Run the program using the `MainForMvc` class as described above.
2.  The initial screen will prompt you to choose a pet avatar. Click the button corresponding to the pet you want.
3.  A dialog box will appear asking you to enter a name for your pet. Type a name and click "OK".
4.  The main game window appears.
    * The left panel shows the pet's name, its current image (which changes based on mood), and a status area for warnings.
    * The right panel displays the current levels of Hunger, Hygiene, Social, and Sleep using progress bars.
5.  Use the action buttons ("Feed", "Clean", "Play", "Sleep") at the bottom right to interact with your pet and manage its needs.
6.  Click the "Step Time" button to advance the game's time by one step. This will cause the pet's needs to decrease.
7.  Keep an eye on the needs bars. They change color (Green -> Orange -> Red) as needs get lower.
8.  Pay attention to the status message area below the pet's image. It will display warnings if a need is critically low or if the pet is exhausted.
9.  If the pet becomes exhausted (Sleep hits 0), it will refuse all actions except "Sleep".
10. If the pet's needs are neglected or Hunger reaches zero, a "Game Over" message will appear, and interactions will be disabled.

### Command-Line Interface (CLI - using `MyPetModelMain`)

1.  Run the program using the `MyPetModelMain` class as described above.
2.  A welcome message and a menu of commands will be displayed.
3.  Enter commands in the format `command n`, where `command` is a single letter and `n` is the number of times to perform the action:
    * `p n`: Play `n` times.
    * `f n`: Feed `n` times.
    * `c n`: Clean `n` times.
    * `s n`: Put pet to sleep `n` times.
    * `a n`: Advance time `n` steps.
    * `x n`: Run a predefined simulation sequence for `n` steps.
4.  After each set of commands, the program will print the updated pet status (needs levels) and current mood.
5.  *Note:* This version starts with a default pet and does not allow choosing the type or name. The program continues until manually stopped or potentially if a PetDeathException is unhandled (though the loop structure might prevent this).

## Design/Model Changes

Based on previous designs, the following key changes have been implemented in the current version:

1.  **Modified Death Rules**: The conditions under which a pet dies have been adjusted.
2.  **Exhaustion Interaction Restriction**: When a pet becomes exhausted (Sleep need reaches 0), it now explicitly refuses all interactions except for the "Sleep" action. This prevents players from forcing activities on a tired pet.
3.  **Imminent Death Warnings**: A warning system has been added to notify the user when a pet is close to dying due to neglect or low needs, giving the user a chance to intervene.
4.  **Pet Customization**: Users now have the ability to choose their pet's avatar type and provide a custom name at the beginning of the game (implemented in the GUI version).

## Assumptions

* A compatible Java Runtime Environment (JRE) is installed on the system where the program is run.
* To use the GUI version (`MainForMvc`), the system must have a graphical display environment.
* The image resource files (e.g., `pets.png`, `Count Meowcula_HAPPY.png`, etc.) are located in an `resources/images` directory accessible via the classpath (typically within the JAR file or in a resources folder during development) for the GUI to display them correctly.

## Limitations

* **No Persistence**: The pet's state is not saved when the application is closed. All progress is lost.
* **Single Warning Display**: Only the most recent warning condition (e.g., critical need, exhaustion) is stored and displayed at a time. If multiple warning conditions occur simultaneously or in rapid succession before the warning is checked, only the last one registered might be shown.
* **Simple Button Interactions (GUI)**: Interaction in the GUI is limited to clicking the predefined action buttons ("Feed", "Clean", "Play", "Sleep", "Step Time"). There are no advanced interactions like dragging items or direct manipulation of the pet.

## Citations

* This project was developed using standard Java SE libraries. No external code libraries or specific online resources were directly incorporated into the final code.