import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class KnowledgeCenter {
    public void show() {
        Stage stage = new Stage();

        VBox root = new VBox(18);
        root.setPadding(new Insets(24));

        Label title = new Label("EV Knowledge Hub");
        title.getStyleClass().add("title");

        Label subtitle = new Label("News, EV models, spare parts, safety, and charging guide");
        subtitle.getStyleClass().add("subtitle");

        VBox card = new VBox(12);
        card.getStyleClass().add("card");

        TitledPane news = new TitledPane("1. EV News",
                new Label("• Ethiopia is increasing EV adoption.\n• Charging infrastructure is a key business opportunity.\n• Cities like Addis Ababa and Debre Birhan can benefit from organized station networks."));

        TitledPane models = new TitledPane("2. Electric Vehicle Models",
                new Label("• BYD Dolphin: affordable city EV\n• Nissan Leaf: common used EV\n• Hyundai Kona EV: long range compact EV\n• Tesla Model 3: premium long-range EV"));

        TitledPane spare = new TitledPane("3. Spare Parts and Estimated Prices",
                new Label("• Type 2 charging cable: 8,000 - 15,000 ETB\n• CCS connector: 12,000 - 25,000 ETB\n• Portable charger: 20,000 - 40,000 ETB\n• Battery module: very expensive, depends on vehicle model"));

        TitledPane battery = new TitledPane("4. Battery Health",
                new Label("• Keep battery between 20% and 80% for daily use.\n• Avoid repeated full fast charging.\n• Do not leave EV at 0% for long time.\n• Park in shade when possible."));

        TitledPane safety = new TitledPane("5. Charging Safety",
                new Label("• Do not charge with damaged cable.\n• Avoid wet connectors.\n• Stop charging if overheating occurs.\n• Use certified stations only."));

        TitledPane emergency = new TitledPane("6. Emergency Support",
                new Label("Support: 8888\nLocation: Debre Birhan / Addis Ababa\nUse map to find nearest available station."));

        card.getChildren().addAll(news, models, spare, battery, safety, emergency);

        Button back = new Button("Close");
        back.setOnAction(e -> stage.close());

        root.getChildren().addAll(title, subtitle, card, back);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 700, 700);
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("CSS not found.");
        }

        stage.setTitle("EV Knowledge Center");
        stage.setScene(scene);
        stage.show();
    }
}
