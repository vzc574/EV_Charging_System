import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class OwnerInterface {
    private DatabaseHelper db = new DatabaseHelper();

    public void show(String username) {
        int ownerId = db.getUserId(username);

        Stage stage = new Stage();
        VBox root = new VBox(18);
        root.setPadding(new Insets(24));

        Label title = new Label("Owner Station Dashboard");
        title.getStyleClass().add("title");

        Label subtitle = new Label("Welcome, " + username + " | Owner ID: " + ownerId);
        subtitle.getStyleClass().add("subtitle");

        HBox metrics = new HBox(15);
        metrics.setAlignment(Pos.CENTER);
        metrics.getChildren().addAll(
                metricCard("Revenue", String.format("%.2f ETB", db.getOwnerRevenue(ownerId))),
                metricCard("My Stations", String.valueOf(db.getOwnerStations(ownerId).size())),
                metricCard("System Stations", String.valueOf(db.countStations()))
        );

        VBox addCard = new VBox(10);
        addCard.getStyleClass().add("card");

        Label addTitle = new Label("Add Charging Station");
        addTitle.getStyleClass().add("subtitle");

        TextField txtStation = new TextField();
        txtStation.setPromptText("Station name, e.g. DBU Fast Charge");

        TextField txtLocation = new TextField();
        txtLocation.setPromptText("Location, e.g. Debre Birhan University");

        HBox coordBox = new HBox(10);
        TextField txtLat = new TextField();
        txtLat.setPromptText("Latitude, e.g. 9.6795");
        TextField txtLon = new TextField();
        txtLon.setPromptText("Longitude, e.g. 39.5326");
        coordBox.getChildren().addAll(txtLat, txtLon);

        ComboBox<String> chargerBox = new ComboBox<>();
        chargerBox.getItems().addAll("Type 2", "CCS", "CHAdeMO", "Fast Charger");
        chargerBox.setPromptText("Charger type");

        TextField txtPrice = new TextField();
        txtPrice.setPromptText("Price per minute");

        Button btnAdd = new Button("Add Station");
        btnAdd.getStyleClass().add("success-button");

        btnAdd.setOnAction(e -> {
            try {
                boolean ok = db.addStation(
                        txtStation.getText().trim(),
                        txtLocation.getText().trim(),
                        Double.parseDouble(txtLat.getText().trim()),
                        Double.parseDouble(txtLon.getText().trim()),
                        chargerBox.getValue(),
                        Double.parseDouble(txtPrice.getText().trim()),
                        ownerId
                );

                if (ok) {
                    new Alert(Alert.AlertType.INFORMATION, "Station added successfully.").show();
                    txtStation.clear(); txtLocation.clear(); txtLat.clear(); txtLon.clear(); txtPrice.clear();
                } else {
                    new Alert(Alert.AlertType.ERROR, "Station add failed. Check database.").show();
                }
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Enter valid latitude, longitude, charger type and price.").show();
            }
        });

        addCard.getChildren().addAll(addTitle, txtStation, txtLocation, coordBox, chargerBox, txtPrice, btnAdd);

        VBox listCard = new VBox(10);
        listCard.getStyleClass().add("card");

        ListView<String> stationList = new ListView<>();
        stationList.getItems().addAll(db.getOwnerStations(ownerId));
        stationList.setPrefHeight(170);

        ListView<String> transactionList = new ListView<>();
        transactionList.getItems().addAll(db.getOwnerTransactions(ownerId));
        transactionList.setPrefHeight(170);

        listCard.getChildren().addAll(new Label("My Stations"), stationList, new Label("Station Activity"), transactionList);

        Button btnLogout = new Button("← Logout");
        btnLogout.setOnAction(e -> {
            stage.close();
            new Main().start(new Stage());
        });

        root.getChildren().addAll(title, subtitle, metrics, addCard, listCard, btnLogout);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 850, 760);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("Owner Dashboard");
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
