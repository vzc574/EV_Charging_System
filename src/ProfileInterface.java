import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

public class ProfileInterface {
    private DatabaseHelper db = new DatabaseHelper();

    public void show(String username) {
        Stage stage = new Stage();

        VBox root = new VBox(22);
        root.setPadding(new Insets(32));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0a0e1a, #0f172a, #0c1425);");

        // ── Header ──
        Label title = new Label("👤 My Profile");
        title.getStyleClass().add("title");

        // ── Profile Card ──
        VBox profileCard = new VBox(18);
        profileCard.getStyleClass().add("profile-card");
        profileCard.setAlignment(Pos.CENTER);
        profileCard.setMaxWidth(500);

        // ── Profile Photo ──
        StackPane photoContainer = new StackPane();
        photoContainer.setAlignment(Pos.CENTER);

        // Default avatar circle
        Circle avatarBg = new Circle(60);
        avatarBg.setFill(Color.web("#1e293b"));
        avatarBg.setStroke(Color.web("#6366f1"));
        avatarBg.setStrokeWidth(3);

        Label avatarInitial = new Label(username.isEmpty() ? "?" : username.substring(0, 1).toUpperCase());
        avatarInitial.setStyle("-fx-font-size: 48px; -fx-font-weight: bold; -fx-text-fill: #818cf8;");

        // Try to load existing profile photo
        ImageView photoView = new ImageView();
        photoView.setFitWidth(120);
        photoView.setFitHeight(120);
        photoView.setPreserveRatio(false);

        // Clip to circle
        Circle clip = new Circle(60, 60, 60);
        photoView.setClip(clip);

        String[] profileData = db.getProfile(username);
        if (profileData != null && profileData[0] != null && !profileData[0].isEmpty()) {
            try {
                File photoFile = new File(profileData[0]);
                if (photoFile.exists()) {
                    photoView.setImage(new Image(photoFile.toURI().toString()));
                    photoContainer.getChildren().add(photoView);
                } else {
                    photoContainer.getChildren().addAll(avatarBg, avatarInitial);
                }
            } catch (Exception e) {
                photoContainer.getChildren().addAll(avatarBg, avatarInitial);
            }
        } else {
            photoContainer.getChildren().addAll(avatarBg, avatarInitial);
        }

        Button btnChangePhoto = new Button("📷 Change Photo");
        btnChangePhoto.getStyleClass().add("outline-button");
        btnChangePhoto.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Profile Photo");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
            );
            File selected = fileChooser.showOpenDialog(stage);
            if (selected != null) {
                try {
                    photoView.setImage(new Image(selected.toURI().toString()));
                    Circle newClip = new Circle(60, 60, 60);
                    photoView.setClip(newClip);
                    photoContainer.getChildren().clear();
                    photoContainer.getChildren().add(photoView);

                    // Save photo path to DB
                    db.saveProfilePhoto(username, selected.getAbsolutePath());
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, "Could not load image.").show();
                }
            }
        });

        // ── Profile Info ──
        Separator sep = new Separator();

        Label lblName = new Label("Display Name");
        lblName.getStyleClass().add("section-label");

        TextField txtDisplayName = new TextField();
        txtDisplayName.setPromptText("Your display name");
        txtDisplayName.setText(username);
        txtDisplayName.setMaxWidth(400);

        Label lblBio = new Label("Bio");
        lblBio.getStyleClass().add("section-label");

        TextArea txtBio = new TextArea();
        txtBio.setPromptText("Tell us about yourself...");
        txtBio.setPrefRowCount(4);
        txtBio.setMaxWidth(400);
        txtBio.setWrapText(true);

        // Load existing bio
        if (profileData != null && profileData[1] != null) {
            txtBio.setText(profileData[1]);
        }
        if (profileData != null && profileData[2] != null && !profileData[2].isEmpty()) {
            txtDisplayName.setText(profileData[2]);
        }

        // ── User Info (read-only) ──
        Label lblRole = new Label("Role");
        lblRole.getStyleClass().add("section-label");

        String userRole = db.authenticate(username, null) != null ? db.authenticate(username, null) : "Unknown";
        // We just show the username's role from the users table
        int userId = db.getUserId(username);
        Label roleDisplay = new Label("User ID: " + userId);
        roleDisplay.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px;");

        // ── Save Button ──
        Button btnSave = new Button("💾 Save Profile");
        btnSave.getStyleClass().add("success-button");
        btnSave.setMaxWidth(400);
        btnSave.setOnAction(e -> {
            boolean ok = db.saveProfile(username, txtDisplayName.getText().trim(), txtBio.getText().trim());
            if (ok) {
                new Alert(Alert.AlertType.INFORMATION, "Profile saved successfully!").show();
            } else {
                new Alert(Alert.AlertType.ERROR, "Could not save profile. Check database.").show();
            }
        });

        Button btnClose = new Button("Close");
        btnClose.getStyleClass().add("outline-button");
        btnClose.setOnAction(e -> stage.close());

        profileCard.getChildren().addAll(
            photoContainer, btnChangePhoto,
            sep, lblName, txtDisplayName,
            lblBio, txtBio,
            roleDisplay,
            btnSave
        );

        root.getChildren().addAll(title, profileCard, btnClose);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        Scene scene = new Scene(scroll, 600, 650);
        addCss(scene);
        stage.setScene(scene);
        stage.setTitle("My Profile - Ethiopia EV");
        stage.setMinWidth(500);
        stage.setMinHeight(400);
        stage.show();
        stage.centerOnScreen();
    }

    private void addCss(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        } catch (Exception e) {
            try {
                scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
            } catch (Exception e2) {
                System.out.println("CSS not found.");
            }
        }
    }
}
