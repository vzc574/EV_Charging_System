import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.application.Platform;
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

        VBox root = new VBox(22);
        root.setPadding(new Insets(32));
        root.getStyleClass().add("root");

        // --- CAR IMAGE ---
        StackPane carImg = new StackPane();
        carImg.setPrefHeight(150);
        try {
            ImageView iv = new ImageView(new Image(getClass().getResource("/resources/driver_car.png").toExternalForm()));
            iv.setFitWidth(900);
            iv.setFitHeight(150);
            iv.setPreserveRatio(false);
            carImg.getChildren().add(iv);
        } catch (Exception e) {
            carImg.getStyleClass().add("image-placeholder");
            Label lblImg = new Label("Insert Your EV Photo Here");
            lblImg.getStyleClass().add("placeholder-text");
            carImg.getChildren().add(lblImg);
        }

        Label title = new Label("🚗 Driver Control Panel");
        title.getStyleClass().add("title");

        Label welcome = new Label("Welcome, " + username);
        welcome.getStyleClass().add("subtitle");

        HBox topButtons = new HBox(12);
        topButtons.setAlignment(Pos.CENTER_LEFT);
        Button btnMap = new Button("🗺 View Map");
        Button btnProfile = new Button("👤 Profile");
        Button btnGame = new Button("🎮 Parking Game");
        Button btnLogout = new Button("← Logout");
        topButtons.getChildren().addAll(btnMap, btnProfile, btnGame, btnLogout);

        btnMap.setOnAction(e -> new StationMap().showMap());
        btnProfile.setOnAction(e -> new ProfileInterface().show(username));
        btnGame.setOnAction(e -> new EVParkingGame().show());
        btnLogout.setOnAction(e -> { stage.close(); new Main().start(new Stage()); });

        // --- MAIN LAYOUT ---
        HBox mainBox = new HBox(20);
        mainBox.setAlignment(Pos.TOP_CENTER);

        // --- LEFT COLUMN: CHARGING & WALLET ---
        VBox leftCol = new VBox(15);
        leftCol.setPrefWidth(450);

        // Wallet Card
        VBox walletCard = new VBox(12);
        walletCard.getStyleClass().add("card");
        Label walletTitle = new Label("💳 Virtual Wallet");
        walletTitle.getStyleClass().add("subtitle");
        Label lblBalance = new Label("Balance: Check your Chapa account");
        lblBalance.getStyleClass().add("metric-number");
        Button btnTopUp = new Button("Add Credits via Chapa");
        btnTopUp.getStyleClass().add("success-button");
        btnTopUp.setMaxWidth(Double.MAX_VALUE);
        walletCard.getChildren().addAll(walletTitle, lblBalance, btnTopUp);

        // Charging Card
        VBox chargingCard = new VBox(15);
        chargingCard.getStyleClass().add("card");
        Label chargingTitle = new Label("⚡ Charging Command");
        chargingTitle.getStyleClass().add("subtitle");
        ComboBox<String> stationCombo = new ComboBox<>();
        stationCombo.setMaxWidth(Double.MAX_VALUE);
        refreshStations(stationCombo);
        Button btnReserve = new Button("Pre-book Station");
        btnReserve.getStyleClass().add("warning-button");
        btnReserve.setMaxWidth(Double.MAX_VALUE);
        Button btnPlugIn = new Button("Start Session");
        btnPlugIn.getStyleClass().add("success-button");
        btnPlugIn.setMaxWidth(Double.MAX_VALUE);
        Button btnUnplug = new Button("Stop Session");
        btnUnplug.getStyleClass().add("danger-button");
        btnUnplug.setMaxWidth(Double.MAX_VALUE);
        btnUnplug.setDisable(true);
        Label lblStatus = new Label("System Status: Standby");
        Label lblTimer = new Label("Est. Cost: 0.00 ETB");
        chargingCard.getChildren().addAll(chargingTitle, new Label("Select Station"), stationCombo, btnReserve, btnPlugIn, btnUnplug, lblStatus, lblTimer);

        leftCol.getChildren().addAll(walletCard, chargingCard);

        // --- RIGHT COLUMN: ACTIVITY & FAVORITES ---
        VBox rightCol = new VBox(15);
        rightCol.setPrefWidth(450);

        VBox activityCard = new VBox(15);
        activityCard.getStyleClass().add("card");
        Label activityTitle = new Label("📊 Your Activity");
        activityTitle.getStyleClass().add("subtitle");

        TabPane logs = new TabPane();
        Tab tabHistory = new Tab("History");
        ListView<String> historyList = new ListView<>();
        historyList.getItems().addAll(db.getChargingHistory(username));
        tabHistory.setContent(historyList);

        Tab tabRes = new Tab("Bookings");
        ListView<String> reservations = new ListView<>();
        reservations.getItems().addAll(db.getReservationsForDriver(username));
        tabRes.setContent(reservations);

        Tab tabFavs = new Tab("⭐ Favorites");
        ListView<String> favorites = new ListView<>();
        favorites.getItems().addAll("Skyline Fast Charge - Bole", "Hilton Hotel Level 2", "Unity Park Green Point");
        tabFavs.setContent(favorites);

        logs.getTabs().addAll(tabHistory, tabRes, tabFavs);
        activityCard.getChildren().addAll(activityTitle, logs);

        // Energy Estimation Card
        VBox energyCard = new VBox(12);
        energyCard.getStyleClass().add("card");
        Label energyTitle = new Label("📉 Energy Insights");
        energyTitle.getStyleClass().add("subtitle");
        ProgressBar energyBar = new ProgressBar(0.65);
        energyBar.setMaxWidth(Double.MAX_VALUE);
        energyCard.getChildren().addAll(energyTitle, new Label("Efficiency Score: 85%"), energyBar, new Label("Estimated Range: 240 km"));

        rightCol.getChildren().addAll(activityCard, energyCard);

        mainBox.getChildren().addAll(leftCol, rightCol);

        root.getChildren().addAll(carImg, title, welcome, topButtons, mainBox);

        // --- LOGIC ---
        btnPlugIn.setOnAction(e -> {
            activeStation = stationCombo.getValue();
            if (activeStation == null) { new Alert(Alert.AlertType.WARNING, "Select station.").show(); return; }
            sessionStart = LocalDateTime.now();
            if (db.startSession(username, "Standard EV", activeStation, sessionStart)) {
                lblStatus.setText("⚡ Charging Active at " + activeStation);
                btnPlugIn.setDisable(true); btnUnplug.setDisable(false); stationCombo.setDisable(true);
            }
        });

        btnUnplug.setOnAction(e -> {
            LocalDateTime end = LocalDateTime.now();
            long seconds = Duration.between(sessionStart, end).getSeconds();
            double minutes = Math.max(1.0, seconds / 60.0);
            currentCost = minutes * 5.0;

            if (db.stopSession(username, end, currentCost)) {
                lblStatus.setText("✅ Session complete — Payment pending");
                lblTimer.setText(String.format("Cost: %.2f ETB", currentCost));
                btnUnplug.setDisable(true);
                btnPlugIn.setDisable(false);
                stationCombo.setDisable(false);
                historyList.getItems().setAll(db.getChargingHistory(username));

                // Launch Chapa payment for the session cost
                double finalCost    = currentCost;
                String finalStation = activeStation;
                String email        = username.toLowerCase().replaceAll("[^a-z0-9]", "") + "@ethiopia-ev.app";

                new Thread(() -> {
                    ChapaPayment.PaymentInit init = ChapaPayment.initialize(
                        email, username, "Driver",
                        finalCost,
                        "EV Charging at " + finalStation
                    );
                    Platform.runLater(() -> {
                        if (init == null) {
                            new Alert(Alert.AlertType.ERROR,
                                "Could not reach Chapa payment gateway.\n" +
                                "Check your API key and internet connection.\n" +
                                "Your session has been saved — pay later."
                            ).show();
                            return;
                        }
                        ChapaCheckoutWindow.open(
                            init.checkoutUrl, init.txRef, finalCost,
                            new ChapaCheckoutWindow.PaymentCallback() {
                                @Override public void onSuccess() {
                                    lblStatus.setText("✅ Session complete — Paid via Chapa");
                                    new Alert(Alert.AlertType.INFORMATION,
                                        String.format("Payment of %.2f ETB confirmed by Chapa!", finalCost)
                                    ).show();
                                }
                                @Override public void onFailure() {
                                    lblStatus.setText("⚠ Session saved — Payment not completed");
                                    new Alert(Alert.AlertType.WARNING,
                                        "Payment was cancelled or not confirmed.\n" +
                                        "Your session is saved. Please pay when ready."
                                    ).show();
                                }
                            }
                        );
                    });
                }).start();
            }
        });

        // Add Credits → Chapa top-up
        btnTopUp.setOnAction(e -> {
            ChoiceDialog<String> dlg = new ChoiceDialog<>("200", "50", "100", "200", "500", "1000");
            dlg.setTitle("Add Credits");
            dlg.setHeaderText("Top up your EV wallet via Chapa");
            dlg.setContentText("Select amount (ETB):");
            dlg.showAndWait().ifPresent(amountStr -> {
                double amount = Double.parseDouble(amountStr);
                String email  = username.toLowerCase().replaceAll("[^a-z0-9]", "") + "@ethiopia-ev.app";

                btnTopUp.setText("Connecting to Chapa…");
                btnTopUp.setDisable(true);

                new Thread(() -> {
                    ChapaPayment.PaymentInit init = ChapaPayment.initialize(
                        email, username, "Driver",
                        amount,
                        "EV Wallet Top-Up"
                    );
                    Platform.runLater(() -> {
                        btnTopUp.setText("Add Credits via Chapa");
                        btnTopUp.setDisable(false);

                        if (init == null) {
                            new Alert(Alert.AlertType.ERROR,
                                "Could not connect to Chapa.\n" +
                                "Check your API key and internet connection."
                            ).show();
                            return;
                        }
                        ChapaCheckoutWindow.open(
                            init.checkoutUrl, init.txRef, amount,
                            new ChapaCheckoutWindow.PaymentCallback() {
                                @Override public void onSuccess() {
                                    lblBalance.setText("+" + amountStr + " ETB added via Chapa ✓");
                                    new Alert(Alert.AlertType.INFORMATION,
                                        amountStr + " ETB successfully added to your wallet!"
                                    ).show();
                                }
                                @Override public void onFailure() {
                                    new Alert(Alert.AlertType.WARNING,
                                        "Top-up cancelled or payment not confirmed."
                                    ).show();
                                }
                            }
                        );
                    });
                }).start();
            });
        });

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-focus-color: transparent;");

        Scene scene = new Scene(scroll, 1100, 700);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("Driver Dashboard - Ethiopia EV");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setMaximized(true);
        stage.show();
    }

    private void refreshStations(ComboBox<String> combo) {
        combo.setItems(FXCollections.observableArrayList(db.getAvailableStations()));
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


