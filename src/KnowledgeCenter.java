import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;

public class KnowledgeCenter {
    private List<TitledPane> allPanes = new ArrayList<>();

    public void show() {
        Stage stage = new Stage();

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.getStyleClass().add("root");

        Label title = new Label("🔋 Global EV Educational Hub");
        title.getStyleClass().add("title");

        Label subtitle = new Label("A Comprehensive 30-Part Guide to Electric Mobility and Technology");
        subtitle.getStyleClass().add("subtitle");

        // --- SEARCH SECTION ---
        HBox searchBox = new HBox(12);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        TextField txtSearch = new TextField();
        txtSearch.setPromptText("🔍 Search any concept (e.g. Inverter, Lithium, Duty Free)...");
        txtSearch.getStyleClass().add("search-field");
        txtSearch.setPrefWidth(500);
        searchBox.getChildren().addAll(new Label("Topic Filter:"), txtSearch);

        VBox cardContainer = new VBox(15);
        cardContainer.getStyleClass().add("card");

        // ================= GROUP 1: EV BASICS =================
        addSectionHeader(cardContainer, "SECTION 1: FUNDAMENTAL CONCEPTS");
        
        addTopic(cardContainer, "01. What is an Electric Vehicle (EV)?", 
            "An Electric Vehicle (EV) is a vehicle that uses one or more electric motors for propulsion. " +
            "Unlike Internal Combustion Engine (ICE) vehicles that burn fossil fuels, BEVs (Battery Electric Vehicles) " +
            "rely entirely on electricity stored in a high-capacity battery pack. This technology eliminates " +
            "tailpipe emissions and reduces our dependency on imported oil.");

        addTopic(cardContainer, "02. How an EV Moves", 
            "The process starts when you press the accelerator. The controller draws power from the battery and " +
            "converts it to the frequency required by the motor. The electric motor then generates torque, " +
            "which is sent directly to the wheels via a single-speed transmission. There are no gears to shift, " +
            "providing a smooth, continuous surge of power.");

        addTopic(cardContainer, "03. Types of Electric Vehicles", 
            "• BEV (Battery EV): 100% electric. No engine. (e.g. Tesla, BYD)\n" +
            "• PHEV (Plug-in Hybrid): Has a battery and an engine. Can be plugged in. (e.g. Toyota Prius Prime)\n" +
            "• HEV (Hybrid): Small battery charged by the engine/braking. Cannot be plugged in. (e.g. Standard Corolla Hybrid)\n" +
            "• FCEV (Fuel Cell): Uses Hydrogen to create electricity. (e.g. Toyota Mirai)");

        addTopic(cardContainer, "04. Environmental Impact", 
            "EVs are crucial for fighting climate change. They produce zero tailpipe emissions, which improves " +
            "local air quality significantly. Even when considering the electricity grid (which may use some fossil fuels), " +
            "EVs are still much more efficient and cleaner over their lifetime compared to petrol or diesel cars.");

        addTopic(cardTopic(cardContainer), "05. Brief History of Electric Cars", 
            "Electric cars aren't new! In the early 1900s, they were more popular than gas cars because they were " +
            "quiet and didn't require a hand-crank to start. The discovery of cheap oil and the invention of the " +
            "electric starter for gas engines led to their decline, until the 2000s when Lithium-ion tech " +
            "brought them back to the mainstream.");

        // ================= GROUP 2: CORE TECHNOLOGY =================
        addSectionHeader(cardContainer, "SECTION 2: CORE TECHNOLOGY & COMPONENTS");

        addTopic(cardContainer, "06. The Electric Motor", 
            "EV motors are small but incredibly powerful. They offer 'Instant Torque,' meaning you get full " +
            "acceleration the moment you touch the pedal. They have over 90% efficiency compared to roughly " +
            "25-30% for gas engines. Common types include Induction Motors and Permanent Magnet Motors.");

        addTopic(cardContainer, "07. Battery Chemistry: Lithium-Ion", 
            "Most modern EVs use Lithium-Ion batteries. These are preferred for their high energy density (more " +
            "energy in less weight) and long life. Newer chemistries like LFP (Lithium Iron Phosphate) are " +
            "becoming popular because they are safer, cheaper, and do not use expensive Cobalt.");

        addTopic(cardContainer, "08. The Inverter & Controller", 
            "The battery stores DC (Direct Current), but most motors run on AC (Alternating Current). " +
            "The Inverter is the 'brain' that converts DC to AC and controls the speed and torque of the motor " +
            "by varying the frequency of the current. It also handles regenerative braking.");

        addTopic(cardContainer, "09. Regenerative Braking", 
            "When you take your foot off the pedal, the motor runs in reverse and acts as a generator. " +
            "This creates resistance that slows the car down and sends that energy back into the battery. " +
            "This 'One-Pedal Driving' makes driving easier and saves your mechanical brake pads from wearing out.");

        addTopic(cardContainer, "10. Thermal Management Systems", 
            "Batteries are like humans; they like to be at room temperature (around 25°C). " +
            "EVs use liquid cooling or heating systems to keep the battery in its 'happy zone.' " +
            "This ensures fast charging speeds, prevents overheating, and extends the life of the battery pack.");

        // ================= GROUP 3: CHARGING INFRASTRUCTURE =================
        addSectionHeader(cardContainer, "SECTION 3: THE CHARGING ECOSYSTEM");

        addTopic(cardContainer, "11. Level 1 Charging (The Slow Way)", 
            "This involves plugging your car into a standard 220V/240V home outlet using the cable that " +
            "comes with the car. It is slow (adding about 10-15 km of range per hour) but is perfect for " +
            "overnight charging if you don't drive long distances daily.");

        addTopic(cardContainer, "12. Level 2 Charging (Home & Office)", 
            "A dedicated 'Wallbox' charger installed at home or work. It uses higher amperage and can fully " +
            "charge most EVs in 6-10 hours. This is the primary way most EV owners charge their vehicles " +
            "conveniently while they sleep or work.");

        addTopic(cardContainer, "13. Level 3: DC Fast Charging", 
            "These are the high-power stations found on highways. They bypass the car's on-board charger " +
            "and send DC directly to the battery. They can charge an EV from 10% to 80% in as little as " +
            "20 to 45 minutes, making long-distance road trips possible.");

        addTopic(cardContainer, "14. Charging Connectors (CCS, Type 2, GB/T)", 
            "Just like phone chargers, cars have different plugs. Type 2 is common for AC in Europe and Ethiopia. " +
            "CCS (Combined Charging System) is the standard for DC Fast charging. Chinese cars often use " +
            "the GB/T standard. Adapters are available to help bridge these differences.");

        addTopic(cardContainer, "15. Factors Affecting Charging Speed", 
            "Charging isn't always at full speed. It slows down as the battery gets full (the 'Charging Curve'). " +
            "Cold weather, a very hot battery, or sharing power with another car at the station can also " +
            "reduce the speed. Charging from 80% to 100% takes much longer than 20% to 80%.");

        // ================= GROUP 4: OWNERSHIP & MAINTENANCE =================
        addSectionHeader(cardContainer, "SECTION 4: OWNERSHIP & MAINTENANCE");

        addTopic(cardContainer, "16. Total Cost of Ownership (TCO)", 
            "While EVs might cost more to buy, they are much cheaper to own. Electricity is significantly " +
            "cheaper than petrol. You also save on maintenance costs. Over 5-10 years, an EV often " +
            "saves the owner thousands of dollars compared to a gas vehicle.");

        addTopic(cardContainer, "17. Simplified Maintenance", 
            "EVs have about 20 moving parts in their drivetrain, compared to 2,000 in a gas car. " +
            "No oil changes, no spark plugs, no timing belts, no exhaust system, and no transmission fluid. " +
            "Main items are just tires, wiper fluid, cabin air filters, and coolant checks.");

        addTopic(cardContainer, "18. Battery Degradation & Health", 
            "Battery capacity drops very slowly over time. Most modern EV batteries are designed to " +
            "outlast the car itself! After 10 years, most EVs still have 80-90% of their original range. " +
            "Manufacturers usually provide 8-year or 160,000km warranties on the battery.");

        addTopic(cardContainer, "19. Special Tires for EVs", 
            "EVs are heavier and have high torque. They require special tires with 'Low Rolling Resistance' " +
            "to maximize range and stronger sidewalls to handle the extra weight. These tires also have " +
            "foam inside to reduce road noise since the engine is silent.");

        addTopic(cardContainer, "20. Efficient Driving Techniques", 
            "To get the most range: use smooth acceleration, utilize regenerative braking, " +
            "keep your speed steady on highways, and use seat heaters instead of the full cabin heater " +
            "when only you are in the car. Pre-conditioning the car while it's plugged in also saves energy.");

        // ================= GROUP 5: SAFETY & LIMITATIONS =================
        addSectionHeader(cardContainer, "SECTION 5: SAFETY, MYTHS & LIMITATIONS");

        addTopic(cardContainer, "21. EV Safety & High Voltage", 
            "EVs are incredibly safe. The battery is sealed in a crash-proof metal cage at the bottom of the car. " +
            "In a crash, high-voltage sensors automatically disconnect the battery within milliseconds. " +
            "The low center of gravity also makes EVs much less likely to roll over.");

        addTopic(cardContainer, "22. Dealing with 'Range Anxiety'", 
            "Range anxiety is the fear of running out of power. In reality, 90% of daily trips are " +
            "under 50km. With home charging and better maps, range anxiety disappears for most owners. " +
            "Modern EVs with 300km+ range can handle most people's weekly driving on a single charge.");

        addTopic(cardContainer, "23. Cold & Hot Weather Impact", 
            "Extreme temperatures affect range. In very cold weather, batteries are less efficient and " +
            "the heater uses more power. In very hot weather, the cooling system works harder. " +
            "However, smart thermal management in modern EVs minimizes these losses significantly.");

        addTopic(cardContainer, "24. Myth: EVs are more likely to catch fire", 
            "Statistically, gas cars are much more likely to catch fire than EVs. While EV fires " +
            "are harder to put out and require special training for firemen, they occur much less " +
            "frequently (roughly 1 fire per 10,000 EVs vs 1 per 100 gas cars).");

        addTopic(cardContainer, "25. Limitation: Initial Purchase Price", 
            "The main limitation today is the upfront cost, mostly due to expensive battery materials. " +
            "However, prices are falling every year. In Ethiopia, the government's tax removal has " +
            "already made many EVs cheaper than their equivalent petrol counterparts.");

        // ================= GROUP 6: ETHIOPIAN CONTEXT =================
        addSectionHeader(cardContainer, "SECTION 6: THE ETHIOPIAN EV REVOLUTION");

        addTopic(cardContainer, "26. Why Ethiopia is perfect for EVs", 
            "Ethiopia produces 90%+ of its electricity from renewable sources (Hydro/Wind). " +
            "By using EVs, we use our own energy instead of spending billions on imported oil. " +
            "The high altitude of Addis Ababa also favors EVs as they don't lose power like gas engines do.");

        addTopic(cardContainer, "27. Current Government Incentives", 
            "The Ethiopian government is a world leader in EV support. Incentives include: " +
            "• 0% Customs Duty on fully assembled EVs.\n" +
            "• 5% VAT on EVs (compared to higher rates for ICE).\n" +
            "• Strategic goals to convert public transport to 100% electric within years.");

        addTopic(cardContainer, "28. Charging in Ethiopia: Status & Future", 
            "While most charging currently happens at home, public fast chargers are being installed " +
            "at major hotels, gas stations, and malls. Our project aims to connect these stations into " +
            "a unified network to make city-to-city travel seamless across the country.");

        addTopic(cardContainer, "29. Popular Models in the Local Market", 
            "The BYD Dolphin and BYD Atto 3 have become very popular due to their durability. " +
            "Used Nissan Leafs and VW ID.4s are also common sights in Addis Ababa. " +
            "Electric micro-buses and three-wheelers (Bajajs) are the next big wave in local transport.");

        addTopic(cardContainer, "30. Solar Power Integration", 
            "For areas with unstable grids, solar-powered charging stations are the future. " +
            "By using solar panels with battery storage, stations can provide 100% clean, " +
            "reliable energy to EVs anywhere in Ethiopia, independent of the national grid.");

        // --- SEARCH LOGIC ---
        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> {
            cardContainer.getChildren().clear();
            for (TitledPane tp : allPanes) {
                if (tp.getText().toLowerCase().contains(newVal.toLowerCase())) {
                    cardContainer.getChildren().add(tp);
                }
            }
        });

        Button btnClose = new Button("Close Educational Hub");
        btnClose.getStyleClass().add("outline-button");
        btnClose.setOnAction(e -> stage.close());

        root.getChildren().addAll(title, subtitle, searchBox, new Separator(), cardContainer, btnClose);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);

        Scene scene = new Scene(scroll, 1000, 700);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("EV Masterclass - Ethiopia EV Network");
        stage.setMinWidth(800);
        stage.setMinHeight(500);
        stage.setMaximized(true);
        stage.show();
    }

    private void addTopic(VBox container, String title, String content) {
        TitledPane tp = new TitledPane(title, new Label(content));
        tp.setExpanded(false);
        tp.setAnimated(true);
        
        VBox inner = new VBox(12);
        inner.setPadding(new Insets(15));
        
        Label contentLabel = new Label(content);
        contentLabel.setWrapText(true);
        contentLabel.setStyle("-fx-font-size: 14px; -fx-line-spacing: 5;");
        inner.getChildren().add(contentLabel);
        
        StackPane placeholder = new StackPane();
        placeholder.setPrefHeight(200);
        boolean loaded = false;
        try {
            String numStr = title.substring(0, 2).replaceAll("[^0-9]", "");
            if (!numStr.isEmpty()) {
                String imgPath = "/resources/topic_" + String.format("%02d", Integer.parseInt(numStr)) + ".png";
                ImageView iv = new ImageView(new Image(getClass().getResource(imgPath).toExternalForm()));
                iv.setFitWidth(760);
                iv.setFitHeight(200);
                iv.setPreserveRatio(false);
                placeholder.getChildren().add(iv);
                loaded = true;
            }
        } catch (Exception ignored) {}
        if (!loaded) {
            placeholder.getStyleClass().add("image-placeholder");
            Label lbl = new Label("[ Diagram/Image for: " + title + " ]");
            lbl.getStyleClass().add("placeholder-text");
            placeholder.getChildren().add(lbl);
        }
        
        inner.getChildren().add(placeholder);
        tp.setContent(inner);

        allPanes.add(tp);
        container.getChildren().add(tp);
    }

    private void addSectionHeader(VBox container, String text) {
        Label header = new Label(text);
        header.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #38bdf8; -fx-padding: 20 0 5 0;");
        container.getChildren().add(header);
    }

    private VBox cardTopic(VBox container) { return container; }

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


