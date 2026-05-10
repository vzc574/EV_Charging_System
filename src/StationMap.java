import javafx.scene.Scene;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class StationMap {

    private double scaleValue = 1.0;

    private Circle userPoint;
    private Line nearestLine;
    private Label nearestLabel;

    private List<Button> stationButtons = new ArrayList<>();

    public void showMap() {

        Stage stage = new Stage();

        Pane mapPane = new Pane();
        mapPane.setPrefSize(1200, 800);

        ImageView mapImage = new ImageView(
            new Image(
                getClass()
                    .getResource("/resources/debrebirhan_map.png")
                    .toExternalForm()
            )
        );

        mapImage.setFitWidth(1200);
        mapImage.setFitHeight(800);
        mapImage.setPreserveRatio(false);

        Label note = new Label(
            "Click map to set your location.\nYellow line shows nearest station."
        );

        note.setLayoutX(20);
        note.setLayoutY(20);
        note.setStyle(
            "-fx-background-color: rgba(0,0,0,0.7);" +
            "-fx-text-fill: white;" +
            "-fx-padding: 10;" +
            "-fx-font-size: 14px;"
        );

        mapPane.getChildren().addAll(mapImage, note);

        DatabaseHelper db = new DatabaseHelper();
        List<String[]> stations = db.getMapStations();

        for (String[] station : stations) {

            String name = station[0];

            double x = Double.parseDouble(station[1]);
            double y = Double.parseDouble(station[2]);

            String status = station[3];
            String charger = station[4];
            String price = station[5];

            Button marker = createStation(
                x,
                y,
                status.equalsIgnoreCase("Available"),
                name +
                    "\nStatus: " + status +
                    "\nCharger: " + charger +
                    "\nPrice: " + price + " ETB/min"
            );

            stationButtons.add(marker);
            mapPane.getChildren().add(marker);
        }

        mapPane.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {

            if (e.getTarget() instanceof Button) {
                return;
            }

            if (stationButtons.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "No stations found on map. Add stations first.").show();
                return;
            }

            drawNearest(
                mapPane,
                e.getX(),
                e.getY(),
                stationButtons
            );
        });

        Group zoomGroup = new Group(mapPane);

        ScrollPane scrollPane = new ScrollPane(zoomGroup);
        scrollPane.setPannable(true);

        zoomGroup.addEventFilter(ScrollEvent.SCROLL, event -> {

            if (event.getDeltaY() > 0) {
                scaleValue *= 1.1;
            } else {
                scaleValue /= 1.1;
            }

            if (scaleValue < 1.0) {
                scaleValue = 1.0;
            }

            if (scaleValue > 3.0) {
                scaleValue = 3.0;
            }

            zoomGroup.setScaleX(scaleValue);
            zoomGroup.setScaleY(scaleValue);

            event.consume();
        });

        Scene scene = new Scene(scrollPane, 1000, 700);

        stage.setTitle("Debre Birhan EV Map");
        stage.setScene(scene);
        stage.show();
    }

    private Button createStation(
            double x,
            double y,
            boolean available,
            String details
    ) {

        Button station = new Button("⚡");

        station.setLayoutX(x);
        station.setLayoutY(y);

        station.setStyle(
            (available
                ? "-fx-background-color: #22c55e;"
                : "-fx-background-color: #ef4444;")
            +
            "-fx-text-fill: white;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 50;" +
            "-fx-min-width: 42;" +
            "-fx-min-height: 42;"
        );

        station.setOnAction(e -> {

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Station Details");
            alert.setContentText(details);
            alert.show();
        });

        return station;
    }

    private void drawNearest(
            Pane map,
            double userX,
            double userY,
            List<Button> stations
    ) {

        if (userPoint != null) {
            map.getChildren().remove(userPoint);
        }

        if (nearestLine != null) {
            map.getChildren().remove(nearestLine);
        }

        if (nearestLabel != null) {
            map.getChildren().remove(nearestLabel);
        }

        userPoint = new Circle(userX, userY, 10);
        userPoint.setFill(Color.web("#3b82f6"));
        userPoint.setStroke(Color.WHITE);
        userPoint.setStrokeWidth(3);

        Button nearest = null;
        double bestDistance = Double.MAX_VALUE;

        for (Button station : stations) {

            double sx = station.getLayoutX() + 21;
            double sy = station.getLayoutY() + 21;

            double distance = Math.sqrt(
                Math.pow(userX - sx, 2)
                +
                Math.pow(userY - sy, 2)
            );

            if (distance < bestDistance) {
                bestDistance = distance;
                nearest = station;
            }
        }

        double sx = nearest.getLayoutX() + 21;
        double sy = nearest.getLayoutY() + 21;

        nearestLine = new Line(userX, userY, sx, sy);
        nearestLine.setStroke(Color.YELLOW);
        nearestLine.setStrokeWidth(4);

        nearestLabel = new Label(
            "Nearest distance: " +
            String.format("%.0f", bestDistance) +
            " units"
        );

        nearestLabel.setLayoutX(userX + 15);
        nearestLabel.setLayoutY(userY + 15);

        nearestLabel.setStyle(
            "-fx-background-color: rgba(0,0,0,0.7);" +
            "-fx-text-fill: white;" +
            "-fx-padding: 8;"
        );

        map.getChildren().addAll(
            nearestLine,
            userPoint,
            nearestLabel
        );
    }
}