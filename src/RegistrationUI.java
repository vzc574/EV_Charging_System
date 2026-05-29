import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegistrationUI {
    private DatabaseHelper db = new DatabaseHelper();

    public void show() {
        Stage stage = new Stage();
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));

        TextField txtName = new TextField(); txtName.setPromptText("Full Name");
        PasswordField txtPass = new PasswordField(); txtPass.setPromptText("Password");
        
        ComboBox<String> carCombo = new ComboBox<>();
        carCombo.getItems().addAll("Tesla", "Volkswagen", "Nissan", "Hyundai");
        carCombo.setPromptText("Select Car");

        Button btnSubmit = new Button("Register as Driver");
        btnSubmit.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        btnSubmit.setOnAction(e -> {
            int id = (int)(Math.random() * 10000);
            boolean success = db.registerUser(id, txtName.getText(), carCombo.getValue(), "Type 2", txtPass.getText(), "DRIVER");
            if(success) {
                new Alert(Alert.AlertType.INFORMATION, "Registration Successful! Please Login.").show();
                stage.close();
            }
        });

        layout.getChildren().addAll(new Label("Create New Account"), txtName, txtPass, carCombo, btnSubmit);
        stage.setScene(new Scene(layout, 340, 360));
        stage.setTitle("Register - EV Ethiopia");
        stage.setMinWidth(300);
        stage.setMinHeight(300);
        stage.setResizable(false);
        stage.show();
        stage.centerOnScreen();
    }
}