import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class OwnerInterface {
    private DatabaseHelper db = new DatabaseHelper();

    public void show(String username) {
        int ownerId = db.getUserId(username);

        Stage stage = new Stage();
        VBox root = new VBox(22);
        root.setPadding(new Insets(32));
        root.getStyleClass().add("root");

        // --- STATION IMAGE ---
        StackPane stationImg = new StackPane();
        stationImg.setPrefHeight(150);
        try {
            ImageView iv = new ImageView(new Image(getClass().getResource("/resources/owner_station.png").toExternalForm()));
            iv.setFitWidth(900);
            iv.setFitHeight(150);
            iv.setPreserveRatio(false);
            stationImg.getChildren().add(iv);
        } catch (Exception e) {
            stationImg.getStyleClass().add("image-placeholder");
            Label lblImg = new Label("Upload Station Photo Here");
            lblImg.getStyleClass().add("placeholder-text");
            stationImg.getChildren().add(lblImg);
        }

        Label title = new Label("🏢 Station Management");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Welcome back, " + username + " | Partner ID: #" + ownerId);
        subtitle.getStyleClass().add("subtitle");

        HBox metrics = new HBox(15);
        metrics.setAlignment(Pos.CENTER);
        metrics.getChildren().addAll(
                metricCard("Monthly Revenue", String.format("%.2f ETB", db.getOwnerRevenue(ownerId))),
                metricCard("Total Stations", String.valueOf(db.getOwnerStations(ownerId).size())),
                metricCard("Network Reach", String.valueOf(db.countStations()))
        );

        // --- CONTENT SPLIT ---
        HBox mainBox = new HBox(20);
        mainBox.setAlignment(Pos.TOP_CENTER);

        // --- ADD STATION CARD ---
        VBox addCard = new VBox(12);
        addCard.getStyleClass().add("card");
        addCard.setPrefWidth(400);

        Label addTitle = new Label("New Charging Point");
        addTitle.getStyleClass().add("subtitle");

        TextField txtStation = new TextField(); txtStation.setPromptText("Station Name (e.g. Skyline Fast)");
        TextField txtLocation = new TextField(); txtLocation.setPromptText("City/Street");
        
        HBox coords = new HBox(10);
        TextField txtLat = new TextField(); txtLat.setPromptText("Lat (9.6)");
        TextField txtLon = new TextField(); txtLon.setPromptText("Lon (39.5)");
        coords.getChildren().addAll(txtLat, txtLon);

        ComboBox<String> chargerBox = new ComboBox<>();
        chargerBox.getItems().addAll("Level 2", "CCS Fast", "Tesla Supercharger", "GB/T");
        chargerBox.setPromptText("Charger Standard");
        chargerBox.setMaxWidth(Double.MAX_VALUE);

        TextField txtPrice = new TextField(); txtPrice.setPromptText("Price per min (ETB)");

        Button btnAdd = new Button("Activate Station");
        btnAdd.getStyleClass().add("success-button");
        btnAdd.setMaxWidth(Double.MAX_VALUE);

        addCard.getChildren().addAll(addTitle, txtStation, txtLocation, coords, chargerBox, txtPrice, btnAdd);

        // --- LISTINGS CARD ---
        VBox listingsCard = new VBox(12);
        listingsCard.getStyleClass().add("card");
        listingsCard.setPrefWidth(500);

        TabPane tabs = new TabPane();
        Tab tabStations = new Tab("My Stations");
        ListView<String> stationList = new ListView<>();
        stationList.getItems().addAll(db.getOwnerStations(ownerId));
        tabStations.setContent(stationList);

        Tab tabActivity = new Tab("Recent Revenue");
        ListView<String> transactionList = new ListView<>();
        transactionList.getItems().addAll(db.getOwnerTransactions(ownerId));
        tabActivity.setContent(transactionList);

        tabs.getTabs().addAll(tabStations, tabActivity);
        listingsCard.getChildren().addAll(new Label("Real-time Overview"), tabs);

        mainBox.getChildren().addAll(addCard, listingsCard);

        Button btnLogout = new Button("← Logout");
        btnLogout.getStyleClass().add("outline-button");
        btnLogout.setOnAction(e -> {
            stage.close();
            new Main().start(new Stage());
        });

        root.getChildren().addAll(stationImg, title, subtitle, metrics, mainBox, btnLogout);

        // --- LOGIC ---
        btnAdd.setOnAction(e -> {
            try {
                if (db.addStation(txtStation.getText(), txtLocation.getText(), 
                    Double.parseDouble(txtLat.getText()), Double.parseDouble(txtLon.getText()), 
                    chargerBox.getValue(), Double.parseDouble(txtPrice.getText()), ownerId)) {
                    new Alert(Alert.AlertType.INFORMATION, "Station Live!").show();
                    stationList.getItems().setAll(db.getOwnerStations(ownerId));
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Invalid Input Data.").show();
            }
        });

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-focus-color: transparent;");

        Scene scene = new Scene(scroll, 1000, 700);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("Partner Dashboard - Ethiopia EV");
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

