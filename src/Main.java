import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;      
import javafx.scene.image.ImageView;  
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class Main extends Application {
    private DatabaseHelper db = new DatabaseHelper();

    @Override
    public void start(Stage primaryStage) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);

        // --- LOGO SECTION (Fixed) ---
        try {
            java.net.URL imageUrl = getClass().getResource("/resources/logo.png");
            if (imageUrl != null) {
                Image img = new Image(imageUrl.toExternalForm());
                ImageView logoView = new ImageView(img);
                logoView.setFitWidth(120); 
                logoView.setPreserveRatio(true);
                layout.getChildren().add(logoView); 
            }
        } catch (Exception ex) {
            System.out.println("Logo error: " + ex.getMessage());
        }

        Label lblTitle = new Label("Ethiopia EV Network");
        lblTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");

        // --- LOGIN FIELDS ---
        TextField txtUser = new TextField();
        txtUser.setPromptText("Username");
        txtUser.setMaxWidth(250);

        PasswordField txtPass = new PasswordField();
        txtPass.setPromptText("Password");
        txtPass.setMaxWidth(250);

        Button btnLogin = new Button("Login");
        btnLogin.setMinWidth(250);
        btnLogin.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;");

        btnLogin.setOnAction(event -> {
            String username = txtUser.getText();
            String password = txtPass.getText();
            String role = db.authenticate(username, password);

            // DEBUG: See exactly what the DB returns in your terminal
            System.out.println("Login Attempt: " + username + " | Role Found: " + role);

            if (role != null) {
                primaryStage.close();
                // We use trim() and upperCase to prevent matching errors
                String userRole = role.trim().toUpperCase();
                
                if (userRole.equals("ADMIN")) {
                    new AdminInterface().show();
                } else if (userRole.equals("OWNER")) {
                    new OwnerInterface().show(username); 
                } else if (userRole.equals("DRIVER")) {
                    new DriverInterface().show(username);
                }
            } else {
                new Alert(Alert.AlertType.ERROR, "Login Failed. Check Username/Password or Database Connection.").show();
            }
        });

        // --- CREATE ACCOUNT & INFO BUTTONS ---
        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER);

        Button btnRegister = new Button("Create Account");
        btnRegister.setOnAction(e -> showRegistrationDialog());

        Button btnInfo = new Button("Manual");
        btnInfo.setOnAction(e -> new KnowledgeCenter().show());

        actionButtons.getChildren().addAll(btnRegister, btnInfo);

        layout.getChildren().addAll(lblTitle, txtUser, txtPass, btnLogin, new Separator(), actionButtons);
        
        Scene scene = new Scene(layout, 400, 600);

// LOAD CSS
scene.getStylesheets().add(
    getClass().getResource("style.css").toExternalForm()
);

primaryStage.setScene(scene);
        primaryStage.setTitle("Ethiopia EV - Login");
        primaryStage.show();
    }

    // --- FULL REGISTRATION DIALOG ---
    private void showRegistrationDialog() {
        Stage regStage = new Stage();
        VBox regLayout = new VBox(10);
        regLayout.setPadding(new Insets(20));

        TextField regName = new TextField(); regName.setPromptText("Full Name");
        PasswordField regPass = new PasswordField(); regPass.setPromptText("Password");
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("DRIVER", "OWNER");
        roleBox.setPromptText("Select Role");

        Button btnSubmit = new Button("Register");
        btnSubmit.setOnAction(e -> {
            int id = (int)(Math.random() * 9000) + 1000;
            boolean success = db.registerUser(id, regName.getText(), "Standard", "Type2", regPass.getText(), roleBox.getValue());
            if (success) {
                new Alert(Alert.AlertType.INFORMATION, "Account Created! You can now login.").show();
                regStage.close();
            } else {
                new Alert(Alert.AlertType.ERROR, "Registration Failed.").show();
            }
        });

        regLayout.getChildren().addAll(new Label("New Account"), regName, regPass, roleBox, btnSubmit);
        regStage.setScene(new Scene(regLayout, 300, 400));
        regStage.show();
    }

    public static void main(String[] args) { launch(args); }
}