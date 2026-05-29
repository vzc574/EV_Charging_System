import javafx.application.Application; // Imports the base Application class for JavaFX
import javafx.geometry.Insets; // Imports Insets for padding and margins
import javafx.geometry.Pos; // Imports Pos for alignment positioning
import javafx.scene.Scene; // Imports Scene class for the JavaFX UI graph
import javafx.scene.control.*; // Imports all UI controls like Button, TextField, Label
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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

        // --- DASHBOARD BRANDING IMAGE ---
        StackPane imagePlaceholder = new StackPane();
        imagePlaceholder.setPrefSize(320, 180);
        try {
            ImageView logoView = new ImageView(new Image(getClass().getResource("/resources/logo.png").toExternalForm()));
            logoView.setFitWidth(320);
            logoView.setFitHeight(180);
            logoView.setPreserveRatio(true);
            imagePlaceholder.getChildren().add(logoView);
        } catch (Exception e) {
            imagePlaceholder.getStyleClass().add("image-placeholder");
            Label placeholderText = new Label("Add Your Branding Image Here");
            placeholderText.getStyleClass().add("placeholder-text");
            imagePlaceholder.getChildren().add(placeholderText);
        }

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

        btnLogin.setOnAction(event -> {
            String username = txtUser.getText();
            String password = txtPass.getText();
            if (username.isEmpty() || password.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Please enter username and password.").show();
                return;
            }
            try {
                String role = db.authenticate(username, password);
                if (role != null) {
                    primaryStage.close();
                    String userRole = role.trim().toUpperCase();
                    if (userRole.equals("ADMIN"))       new AdminInterface().show();
                    else if (userRole.equals("OWNER"))  new OwnerInterface().show(username);
                    else if (userRole.equals("DRIVER")) new DriverInterface().show(username);
                } else {
                    new Alert(Alert.AlertType.ERROR, "Login Failed. Check Username/Password.").show();
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                    "Cannot connect to database.\n" +
                    "Please start OracleServiceXE and OracleXETNSListener\n" +
                    "from Windows Services (run as Administrator)."
                ).show();
            }
        });

        loginCard.getChildren().addAll(new Label("User Login"), txtUser, txtPass, btnLogin); // Adds title, fields, and button to login card

        // --- FOOTER BUTTONS --- // Comment indicating the footer buttons section
        HBox footerButtons = new HBox(15); // Creates a horizontal box for footer buttons with 15px spacing
        footerButtons.setAlignment(Pos.CENTER); // Aligns the footer buttons to the center

        Button btnRegister = new Button("Create Account");
        btnRegister.getStyleClass().add("outline-button");
        btnRegister.setOnAction(e -> showRegistrationDialog());

        Button btnInfo = new Button("Knowledge Hub");
        btnInfo.getStyleClass().add("outline-button");
        btnInfo.setOnAction(e -> new KnowledgeCenter().show());

        Button btnGame = new Button("🎮 Parking Game");
        btnGame.getStyleClass().add("outline-button");
        btnGame.setOnAction(e -> new EVParkingGame().show());

        footerButtons.getChildren().addAll(btnRegister, btnInfo, btnGame);

        layout.getChildren().addAll(imagePlaceholder, header, loginCard, footerButtons); // Adds all main components to root layout

        Scene scene = new Scene(layout, 450, 720);
        addCss(scene);

        primaryStage.setScene(scene);
        primaryStage.setTitle("Ethiopia EV - Login");
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(500);
        primaryStage.setResizable(false);
        primaryStage.show();
        primaryStage.centerOnScreen();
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

        btnSubmit.setOnAction(e -> {
            if (regName.getText().isEmpty() || regPass.getText().isEmpty() || roleBox.getValue() == null) {
                new Alert(Alert.AlertType.WARNING, "Please fill all fields and select a role.").show();
                return;
            }
            try {
                int id = (int) (Math.random() * 9000) + 1000;
                boolean success = db.registerUser(id, regName.getText(), "Standard", "Type2",
                        regPass.getText(), roleBox.getValue());
                if (success) {
                    new Alert(Alert.AlertType.INFORMATION, "Account Created! You can now login.").show();
                    regStage.close();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Registration Failed. Username may already exist.").show();
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR,
                    "Cannot connect to database.\n" +
                    "Please start OracleServiceXE and OracleXETNSListener\n" +
                    "from Windows Services (run as Administrator)."
                ).show();
            }
        });

        regCard.getChildren().addAll(regName, regPass, roleBox, btnSubmit); // Adds form fields and submit button to card
        regLayout.getChildren().addAll(regTitle, regCard); // Adds title and card to the registration layout

        Scene scene = new Scene(regLayout, 380, 440);
        addCss(scene);
        regStage.setScene(scene);
        regStage.setTitle("New Account Registration");
        regStage.setMinWidth(340);
        regStage.setMinHeight(380);
        regStage.setResizable(false);
        regStage.show();
        regStage.centerOnScreen();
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
