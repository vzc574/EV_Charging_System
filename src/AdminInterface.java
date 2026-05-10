import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminInterface {
    private DatabaseHelper db = new DatabaseHelper();

    public void show() {
        Stage stage = new Stage();

        VBox root = new VBox(18);
        root.setPadding(new Insets(24));

        Label title = new Label("Admin Control Center");
        title.getStyleClass().add("title");

        HBox metrics = new HBox(15);
        metrics.setAlignment(Pos.CENTER);

       metrics.getChildren().addAll(
    metricCard("Users", "0"),
    metricCard("Stations", "0"),
    metricCard("Reservations", "0"),
    metricCard("Revenue", "0 ETB")
);

        VBox ownerCard = new VBox(10);
        ownerCard.getStyleClass().add("card");

        Label ownerTitle = new Label("Register Station Owner");
        ownerTitle.getStyleClass().add("subtitle");

        TextField txtOwnerName = new TextField();
        txtOwnerName.setPromptText("Owner full name");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Owner password");

        Button btnRegisterOwner = new Button("Register Owner");
        btnRegisterOwner.getStyleClass().add("success-button");

        btnRegisterOwner.setOnAction(e -> {
            if (txtOwnerName.getText().trim().isEmpty() || txtPassword.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Enter owner name and password.").show();
                return;
            }

            int id = (int)(Math.random() * 9000) + 1000;
            boolean ok = db.registerUser(id, txtOwnerName.getText().trim(), "N/A", "N/A", txtPassword.getText(), "OWNER");

            if (ok) {
                new Alert(Alert.AlertType.INFORMATION, "Owner registered successfully.").show();
                txtOwnerName.clear();
                txtPassword.clear();
            } else {
                new Alert(Alert.AlertType.ERROR, "Owner registration failed. Check database.").show();
            }
        });

        ownerCard.getChildren().addAll(ownerTitle, txtOwnerName, txtPassword, btnRegisterOwner);

        VBox manageCard = new VBox(10);
        manageCard.getStyleClass().add("card");

        Label manageTitle = new Label("System Management");
        manageTitle.getStyleClass().add("subtitle");

        TextField txtDelete = new TextField();
        txtDelete.setPromptText("Username to delete");

        Button btnDelete = new Button("Remove User");
        btnDelete.getStyleClass().add("danger-button");

        btnDelete.setOnAction(e -> {
            if (db.deleteUser(txtDelete.getText().trim())) {
                new Alert(Alert.AlertType.INFORMATION, "User deleted.").show();
                txtDelete.clear();
            } else {
                new Alert(Alert.AlertType.ERROR, "User was not deleted. Check username.").show();
            }
        });

        ListView<String> stationsList = new ListView<>();
        stationsList.getItems().addAll(db.getAllStationDetails());
        stationsList.setPrefHeight(170);

        manageCard.getChildren().addAll(manageTitle, txtDelete, btnDelete, new Label("All Stations"), stationsList);

        Button btnLogout = new Button("← Logout");
        btnLogout.setOnAction(e -> {
            stage.close();
            new Main().start(new Stage());
        });

        root.getChildren().addAll(title, metrics, ownerCard, manageCard, btnLogout);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 850, 700);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("Admin Dashboard");
        stage.show();
    }

    private VBox metricCard(String name, String value) {
        VBox box = new VBox(5);
        box.getStyleClass().add("metric-card");
        Label n = new Label(name);
        Label v = new Label(value);
        v.getStyleClass().add("metric-number");
        box.getChildren().addAll(n, v);
        return box;
    }

    private void addCss(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS not found.");
        }
    }
}
