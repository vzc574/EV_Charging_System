import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import java.time.LocalDateTime;
import java.time.Duration;

public class DriverInterface {
    private DatabaseHelper db = new DatabaseHelper();
    private LocalDateTime sessionStart;
    private double currentCost = 0.0;
    private String activeStation = "";

    public void show(String username) {
        Stage stage = new Stage();

        VBox root = new VBox(18);
        root.setPadding(new Insets(24));

        Label title = new Label("Driver EV Dashboard");
        title.getStyleClass().add("title");

        Label welcome = new Label("Welcome, " + username);
        welcome.getStyleClass().add("subtitle");

        HBox topButtons = new HBox(12);
        topButtons.setAlignment(Pos.CENTER_LEFT);

        Button btnMap = new Button("🗺 View Live Map");
        Button btnRefresh = new Button("Refresh Stations");
        Button btnLogout = new Button("← Logout");

        btnMap.setOnAction(e -> new StationMap().showMap());
        btnLogout.setOnAction(e -> {
            stage.close();
            new Main().start(new Stage());
        });

        topButtons.getChildren().addAll(btnMap, btnRefresh, btnLogout);

        VBox chargingCard = new VBox(10);
        chargingCard.getStyleClass().add("card");

        Label chargingTitle = new Label("Charging Control");
        chargingTitle.getStyleClass().add("subtitle");

        ComboBox<String> stationCombo = new ComboBox<>();
        refreshStations(stationCombo);

        Button btnReserve = new Button("Reserve Selected Station");
        Button btnPlugIn = new Button("Plug In / Start");
        Button btnUnplug = new Button("Unplug / Stop");
        Button btnTelebirr = new Button("Pay with Telebirr");

        btnReserve.getStyleClass().add("warning-button");
        btnPlugIn.getStyleClass().add("success-button");

        btnUnplug.setDisable(true);
        btnTelebirr.setDisable(true);

        Label lblStatus = new Label("Status: Ready");
        Label lblTimer = new Label("Duration: 0 mins | Cost: 0.00 ETB");

        btnReserve.setOnAction(e -> {
            String selected = stationCombo.getValue();
            if (selected == null) {
                new Alert(Alert.AlertType.WARNING, "Select a station first.").show();
                return;
            }
            boolean ok = db.makeReservation(username, selected, LocalDateTime.now().plusHours(1));
            if (ok) new Alert(Alert.AlertType.INFORMATION, "Reservation created for 1 hour from now.").show();
            else new Alert(Alert.AlertType.ERROR, "Reservation failed.").show();
        });

        btnPlugIn.setOnAction(e -> {
            activeStation = stationCombo.getValue();
            if (activeStation == null) {
                new Alert(Alert.AlertType.WARNING, "Please select a station.").show();
                return;
            }

            sessionStart = LocalDateTime.now();
            if (db.startSession(username, "Standard EV", activeStation, sessionStart)) {
                db.updateStationStatus(activeStation, "Occupied");
                lblStatus.setText("Charging at: " + activeStation);
                btnPlugIn.setDisable(true);
                btnUnplug.setDisable(false);
                stationCombo.setDisable(true);
                btnLogout.setDisable(true);
            } else {
                new Alert(Alert.AlertType.ERROR, "Could not start charging session. Check database.").show();
            }
        });

        btnUnplug.setOnAction(e -> {
            LocalDateTime end = LocalDateTime.now();
            long seconds = Duration.between(sessionStart, end).getSeconds();
            double minutes = Math.max(1.0, seconds / 60.0);
            currentCost = minutes * 5.0;

            if (db.stopSession(username, end, currentCost)) {
                db.updateStationStatus(activeStation, "Available");
                lblStatus.setText("Charging finished.");
                lblTimer.setText(String.format("Duration: %.1f mins | Total: %.2f ETB", minutes, currentCost));
                btnUnplug.setDisable(true);
                btnTelebirr.setDisable(false);
            } else {
                new Alert(Alert.AlertType.ERROR, "Could not stop session.").show();
            }
        });

        btnTelebirr.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Telebirr Payment");
            dialog.setHeaderText("Amount Due: " + String.format("%.2f ETB", currentCost));
            dialog.setContentText("Enter Telebirr Number:");

            dialog.showAndWait().ifPresent(phone -> {
                if (db.processTelebirrPayment(username, currentCost, phone)) {
                    new Alert(Alert.AlertType.INFORMATION, "Payment successful.").show();
                    btnTelebirr.setDisable(true);
                    btnPlugIn.setDisable(false);
                    stationCombo.setDisable(false);
                    btnLogout.setDisable(false);
                    refreshStations(stationCombo);
                } else {
                    new Alert(Alert.AlertType.ERROR, "Payment failed.").show();
                }
            });
        });

        btnRefresh.setOnAction(e -> refreshStations(stationCombo));

        chargingCard.getChildren().addAll(
                chargingTitle, new Label("Available Stations"), stationCombo,
                btnReserve, btnPlugIn, btnUnplug, lblStatus, lblTimer, btnTelebirr
        );

        VBox historyCard = new VBox(10);
        historyCard.getStyleClass().add("card");

        ListView<String> reservations = new ListView<>();
        reservations.getItems().addAll(db.getReservationsForDriver(username));
        reservations.setPrefHeight(120);

        ListView<String> history = new ListView<>();
        history.getItems().addAll(db.getChargingHistory(username));
        history.setPrefHeight(140);

        TextField txtFeedbackStation = new TextField();
        txtFeedbackStation.setPromptText("Station name for feedback");

        ComboBox<Integer> ratingBox = new ComboBox<>();
        ratingBox.getItems().addAll(1, 2, 3, 4, 5);
        ratingBox.setPromptText("Rating");

        TextArea txtFeedback = new TextArea();
        txtFeedback.setPromptText("Write feedback");
        txtFeedback.setPrefRowCount(3);

        Button btnFeedback = new Button("Submit Feedback");
        btnFeedback.setOnAction(e -> {
            if (ratingBox.getValue() == null) {
                new Alert(Alert.AlertType.WARNING, "Select rating.").show();
                return;
            }
            boolean ok = db.addFeedback(username, txtFeedbackStation.getText().trim(), ratingBox.getValue(), txtFeedback.getText().trim());
            if (ok) new Alert(Alert.AlertType.INFORMATION, "Feedback submitted.").show();
            else new Alert(Alert.AlertType.ERROR, "Feedback failed.").show();
        });

        historyCard.getChildren().addAll(
                new Label("My Reservations"), reservations,
                new Label("Charging History"), history,
                new Label("Feedback"), txtFeedbackStation, ratingBox, txtFeedback, btnFeedback
        );

        root.getChildren().addAll(title, welcome, topButtons, chargingCard, historyCard);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 850, 780);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("Driver Dashboard");
        stage.show();
    }

    private void refreshStations(ComboBox<String> combo) {
        combo.setItems(FXCollections.observableArrayList(db.getAvailableStations()));
    }

    private void addCss(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS not found.");
        }
    }
}
