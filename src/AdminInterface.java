import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AdminInterface {
    private DatabaseHelper db = new DatabaseHelper();

    public void show() {
        Stage stage = new Stage();

        VBox root = new VBox(22);
        root.setPadding(new Insets(32));
        root.getStyleClass().add("root");

        // --- HEADER IMAGE ---
        StackPane headerImg = new StackPane();
        headerImg.setPrefHeight(120);
        try {
            ImageView iv = new ImageView(new Image(getClass().getResource("/resources/admin_header.png").toExternalForm()));
            iv.setFitWidth(900);
            iv.setFitHeight(120);
            iv.setPreserveRatio(false);
            headerImg.getChildren().add(iv);
        } catch (Exception e) {
            headerImg.getStyleClass().add("image-placeholder");
            Label lblImg = new Label("Admin Center Header Image");
            lblImg.getStyleClass().add("placeholder-text");
            headerImg.getChildren().add(lblImg);
        }

        Label title = new Label("👑 System Administration");
        title.getStyleClass().add("title");

        // --- REAL METRICS ---
        HBox metrics = new HBox(15);
        metrics.setAlignment(Pos.CENTER);
        metrics.getChildren().addAll(
            metricCard("Total Users", String.valueOf(db.countUsers())),
            metricCard("Active Stations", String.valueOf(db.countStations())),
            metricCard("Reservations", String.valueOf(db.countReservations())),
            metricCard("Total Revenue", String.format("%.0f ETB", db.getTotalRevenue()))
        );

        // --- MAIN CONTENT (HBOX) ---
        HBox mainContent = new HBox(20);
        mainContent.setAlignment(Pos.TOP_CENTER);

        // --- LEFT COLUMN: MANAGEMENT ---
        VBox leftCol = new VBox(20);
        leftCol.setPrefWidth(450);

        VBox ownerCard = new VBox(12);
        ownerCard.getStyleClass().add("card");
        Label ownerTitle = new Label("Register Station Owner");
        ownerTitle.getStyleClass().add("subtitle");
        TextField txtOwnerName = new TextField(); txtOwnerName.setPromptText("Full Name");
        PasswordField txtPassword = new PasswordField(); txtPassword.setPromptText("Secure Password");
        Button btnRegisterOwner = new Button("Register Owner");
        btnRegisterOwner.getStyleClass().add("success-button");
        btnRegisterOwner.setMaxWidth(Double.MAX_VALUE);
        ownerCard.getChildren().addAll(ownerTitle, txtOwnerName, txtPassword, btnRegisterOwner);

        VBox deleteCard = new VBox(12);
        deleteCard.getStyleClass().add("card");
        Label deleteTitle = new Label("Account Management");
        deleteTitle.getStyleClass().add("subtitle");
        TextField txtDelete = new TextField(); txtDelete.setPromptText("Username to remove");
        Button btnDelete = new Button("Delete Account");
        btnDelete.getStyleClass().add("danger-button");
        btnDelete.setMaxWidth(Double.MAX_VALUE);
        deleteCard.getChildren().addAll(deleteTitle, txtDelete, btnDelete);

        leftCol.getChildren().addAll(ownerCard, deleteCard);

        // --- RIGHT COLUMN: ACTIVITY ---
        VBox rightCol = new VBox(20);
        rightCol.setPrefWidth(450);

        VBox activityCard = new VBox(12);
        activityCard.getStyleClass().add("card");
        Label activityTitle = new Label("Station Overview");
        activityTitle.getStyleClass().add("subtitle");
        ListView<String> stationsList = new ListView<>();
        stationsList.getItems().addAll(db.getAllStationDetails());
        stationsList.setPrefHeight(300);
        activityCard.getChildren().addAll(activityTitle, stationsList);

        rightCol.getChildren().add(activityCard);

        mainContent.getChildren().addAll(leftCol, rightCol);

        // --- FOOTER ---
        HBox footer = new HBox(20);
        footer.setAlignment(Pos.CENTER);
        Button btnLogout = new Button("← Exit Admin Panel");
        btnLogout.getStyleClass().add("outline-button");
        btnLogout.setOnAction(e -> {
            stage.close();
            new Main().start(new Stage());
        });
        footer.getChildren().add(btnLogout);

        root.getChildren().addAll(headerImg, title, metrics, mainContent, footer);

        // --- LOGIC ---
        btnRegisterOwner.setOnAction(e -> {
            if (txtOwnerName.getText().trim().isEmpty() || txtPassword.getText().trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Missing info.").show(); return;
            }
            int id = (int)(Math.random() * 9000) + 1000;
            if (db.registerUser(id, txtOwnerName.getText().trim(), "N/A", "N/A", txtPassword.getText(), "OWNER")) {
                new Alert(Alert.AlertType.INFORMATION, "Owner Registered.").show();
                txtOwnerName.clear(); txtPassword.clear();
            }
        });

        btnDelete.setOnAction(e -> {
            if (db.deleteUser(txtDelete.getText().trim())) {
                new Alert(Alert.AlertType.INFORMATION, "Deleted.").show();
                txtDelete.clear();
            }
        });

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-focus-color: transparent;");

        Scene scene = new Scene(scroll, 1000, 700);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("Admin Dashboard - Ethiopia EV");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setMaximized(true);
        stage.show();
    }

    private VBox metricCard(String name, String value) {
        VBox box = new VBox(8);
        box.getStyleClass().add("metric-card");
        box.setAlignment(Pos.CENTER);
        Label n = new Label(name);
        Label v = new Label(value);
        v.getStyleClass().add("metric-number");
        box.getChildren().addAll(n, v);
        return box;
    }

    private void addCss(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        } catch (Exception e) {
            try {
                scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
            } catch (Exception e2) {}
        }
    }
}

