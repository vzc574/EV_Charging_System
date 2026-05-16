import javafx.application.Application; // Imports the base Application class for JavaFX
import javafx.geometry.Insets; // Imports Insets for padding and margins
import javafx.geometry.Pos; // Imports Pos for alignment positioning
import javafx.scene.Scene; // Imports Scene class for the JavaFX UI graph
import javafx.scene.control.*; // Imports all UI controls like Button, TextField, Label
import javafx.scene.layout.*; // Imports layout panes like VBox, HBox, StackPane
import javafx.stage.Stage; // Imports Stage class for the main application window

public class Main extends Application { // Main class inheriting from JavaFX Application
    private DatabaseHelper db = new DatabaseHelper(); // Instantiates DatabaseHelper for database operations

    @Override // Overrides the start method from the Application base class
    public void start(Stage primaryStage) { // Main entry point for the JavaFX UI setup
        VBox layout = new VBox(25); // Creates a vertical box layout with 25px spacing
        layout.setPadding(new Insets(40)); // Sets 40px padding around the vertical box
        layout.setAlignment(Pos.CENTER); // Aligns the contents of the layout to the center
        layout.getStyleClass().add("root"); // Adds the 'root' CSS class for styling the layout

        // --- DASHBOARD IMAGE PLACEHOLDER --- // Comment indicating image placeholder section
        StackPane imagePlaceholder = new StackPane(); // Creates a StackPane for layering UI elements
        imagePlaceholder.setPrefSize(320, 180); // Sets preferred dimensions of the placeholder
        imagePlaceholder.getStyleClass().add("image-placeholder"); // Adds CSS class for styling the placeholder
        Label placeholderText = new Label("Add Your Branding Image Here"); // Creates a Label with placeholder text
        placeholderText.getStyleClass().add("placeholder-text"); // Adds CSS class to style the placeholder text
        imagePlaceholder.getChildren().add(placeholderText); // Adds the text label to the placeholder stack

        VBox header = new VBox(5); // Creates a VBox for the header with 5px spacing
        header.setAlignment(Pos.CENTER); // Aligns the header contents to the center
        Label lblTitle = new Label("Ethiopia EV Network"); // Creates the main title label
        lblTitle.getStyleClass().add("title"); // Adds CSS class to style the title
        Label lblSubtitle = new Label("The Smart Choice for Greener Travel"); // Creates the subtitle label
        lblSubtitle.getStyleClass().add("subtitle"); // Adds CSS class to style the subtitle
        header.getChildren().addAll(lblTitle, lblSubtitle); // Adds both labels to the header VBox

        // --- LOGIN CARD --- // Comment indicating the login card section
        VBox loginCard = new VBox(15); // Creates a VBox for login inputs with 15px spacing
        loginCard.getStyleClass().add("card"); // Adds CSS class 'card' for styling the login area
        loginCard.setMaxWidth(350); // Sets a maximum width for the login card
        loginCard.setAlignment(Pos.CENTER); // Aligns the login card contents to the center

        TextField txtUser = new TextField(); // Creates a TextField for username input
        txtUser.setPromptText("Username"); // Sets prompt/placeholder text for username field

        PasswordField txtPass = new PasswordField(); // Creates a PasswordField for secure input
        txtPass.setPromptText("Password"); // Sets prompt/placeholder text for password field

        Button btnLogin = new Button("Login to Dashboard"); // Creates a Button for the login action
        btnLogin.setMinWidth(280); // Sets a minimum width for the login button

        btnLogin.setOnAction(event -> { // Sets an event handler for the login button click
            String username = txtUser.getText(); // Retrieves the entered username text
            String password = txtPass.getText(); // Retrieves the entered password text
            String role = db.authenticate(username, password); // Calls authenticate method on DatabaseHelper

            if (role != null) { // Checks if a role was returned (successful authentication)
                primaryStage.close(); // Closes the main login window upon success
                String userRole = role.trim().toUpperCase(); // Normalizes the returned role string

                if (userRole.equals("ADMIN")) { // Checks if the authenticated user is an ADMIN
                    new AdminInterface().show(); // Shows the AdminInterface window
                } else if (userRole.equals("OWNER")) { // Checks if the authenticated user is an OWNER
                    new OwnerInterface().show(username); // Shows the OwnerInterface window
                } else if (userRole.equals("DRIVER")) { // Checks if the authenticated user is a DRIVER
                    new DriverInterface().show(username); // Shows the DriverInterface window
                }
            } else { // Executed if authentication failed (role is null)
                Alert alert = new Alert(Alert.AlertType.ERROR, "Login Failed. Check Username/Password."); // Creates an error Alert
                alert.show(); // Displays the error Alert to the user
            }
        }); // Closes the login button action handler

        loginCard.getChildren().addAll(new Label("User Login"), txtUser, txtPass, btnLogin); // Adds title, fields, and button to login card

        // --- FOOTER BUTTONS --- // Comment indicating the footer buttons section
        HBox footerButtons = new HBox(15); // Creates a horizontal box for footer buttons with 15px spacing
        footerButtons.setAlignment(Pos.CENTER); // Aligns the footer buttons to the center

        Button btnRegister = new Button("Create Account"); // Creates a registration button
        btnRegister.getStyleClass().add("outline-button"); // Adds outline CSS class to register button
        btnRegister.setOnAction(e -> showRegistrationDialog()); // Sets event handler to show registration dialog

        Button btnInfo = new Button("Knowledge Hub"); // Creates a Knowledge Hub button
        btnInfo.getStyleClass().add("outline-button"); // Adds outline CSS class to info button
        btnInfo.setOnAction(e -> new KnowledgeCenter().show()); // Sets event handler to show Knowledge Center

        footerButtons.getChildren().addAll(btnRegister, btnInfo); // Adds register and info buttons to footer HBox

        layout.getChildren().addAll(imagePlaceholder, header, loginCard, footerButtons); // Adds all main components to root layout

        Scene scene = new Scene(layout, 450, 750); // Creates a Scene with the layout, sizing it to 450x750
        addCss(scene); // Calls helper method to load and apply CSS

        primaryStage.setScene(scene); // Sets the newly created Scene on the primary Stage
        primaryStage.setTitle("Ethiopia EV - Login"); // Sets the window title
        primaryStage.show(); // Makes the primary Stage visible to the user
    } // Ends the start method

    private void showRegistrationDialog() { // Helper method to display the registration dialog
        Stage regStage = new Stage(); // Creates a new Stage (window) for registration
        VBox regLayout = new VBox(20); // Creates a VBox layout with 20px spacing
        regLayout.setPadding(new Insets(30)); // Sets 30px padding around the layout
        regLayout.getStyleClass().add("root"); // Adds 'root' CSS class for styling

        Label regTitle = new Label("Join the Network"); // Creates a title label for registration
        regTitle.getStyleClass().add("title"); // Adds 'title' CSS class for styling

        VBox regCard = new VBox(12); // Creates a VBox for registration form fields with 12px spacing
        regCard.getStyleClass().add("card"); // Adds 'card' CSS class for styling

        TextField regName = new TextField(); // Creates a TextField for full name input
        regName.setPromptText("Full Name"); // Sets prompt text for name field
        PasswordField regPass = new PasswordField(); // Creates a PasswordField for password input
        regPass.setPromptText("Password"); // Sets prompt text for password field
        ComboBox<String> roleBox = new ComboBox<>(); // Creates a ComboBox for selecting user role
        roleBox.getItems().addAll("DRIVER", "OWNER"); // Populates ComboBox with DRIVER and OWNER roles
        roleBox.setPromptText("Select Role"); // Sets prompt text for role ComboBox
        roleBox.setMaxWidth(Double.MAX_VALUE); // Allows ComboBox to expand to maximum width

        Button btnSubmit = new Button("Register Account"); // Creates a submit button for registration
        btnSubmit.setMaxWidth(Double.MAX_VALUE); // Allows submit button to expand to maximum width
        btnSubmit.getStyleClass().add("success-button"); // Adds 'success-button' CSS class for styling

        btnSubmit.setOnAction(e -> { // Sets event handler for submit button click
            int id = (int) (Math.random() * 9000) + 1000; // Generates a random 4-digit ID for the new user
            boolean success = db.registerUser(id, regName.getText(), "Standard", "Type2", regPass.getText(), // Calls registerUser on DB helper
                    roleBox.getValue()); // Passes the selected role from the ComboBox
            if (success) { // Checks if the registration was successful
                new Alert(Alert.AlertType.INFORMATION, "Account Created!").show(); // Displays a success Alert
                regStage.close(); // Closes the registration Stage (window)
            } else { // Executed if the registration failed
                new Alert(Alert.AlertType.ERROR, "Registration Failed.").show(); // Displays an error Alert
            }
        }); // Closes the submit button action handler

        regCard.getChildren().addAll(regName, regPass, roleBox, btnSubmit); // Adds form fields and submit button to card
        regLayout.getChildren().addAll(regTitle, regCard); // Adds title and card to the registration layout

        Scene scene = new Scene(regLayout, 350, 450); // Creates a Scene for the registration window with size 350x450
        addCss(scene); // Calls helper method to load and apply CSS
        regStage.setScene(scene); // Sets the Scene on the registration Stage
        regStage.setTitle("New Account Registration"); // Sets the window title for registration
        regStage.show(); // Makes the registration Stage visible to the user
    } // Ends the showRegistrationDialog method

    private void addCss(Scene scene) { // Helper method to load CSS stylesheets
        try { // Starts try block to catch potential resource loading errors
            scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm()); // Attempts to load capitalized Style.css
        } catch (Exception e) { // Catches exception if capitalized Style.css is not found
            try { // Starts nested try block to attempt loading lowercase style.css
                scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm()); // Attempts to load lowercase style.css
            } catch (Exception e2) { // Catches exception if lowercase style.css is not found
            } // Empty catch block; ignores missing stylesheet
        } // Ends try-catch blocks
    } // Ends the addCss method

    public static void main(String[] args) { // Main execution method for the Java program
        launch(args); // Launches the JavaFX application lifecycle
    } // Ends the main method
} // Ends the Main class
