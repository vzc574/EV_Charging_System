import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.*;
import javafx.stage.*;

/**
 * Opens Chapa's hosted checkout page inside a modal WebView.
 * Detects payment completion via URL change, and falls back to
 * a manual "I've Completed Payment" button that hits the verify API.
 */
public class ChapaCheckoutWindow {

    public interface PaymentCallback {
        void onSuccess();
        void onFailure();
    }

    public static void open(String checkoutUrl,
                            String txRef,
                            double amount,
                            PaymentCallback cb) {

        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle("Chapa Secure Payment — Ethiopia EV Network");

        // ── WebView ──────────────────────────────────────────────────
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();
        engine.load(checkoutUrl);

        Label statusLabel = new Label("Loading secure checkout…");
        statusLabel.setStyle("-fx-text-fill:#94a3b8;-fx-font-size:12px;");

        engine.getLoadWorker().stateProperty().addListener((obs, o, n) -> {
            if (n == Worker.State.SUCCEEDED)
                statusLabel.setText("Chapa Secure Checkout  🔒");
            else if (n == Worker.State.FAILED)
                statusLabel.setText("⚠ Page load failed — check internet");
        });

        // Auto-detect redirect to return_url (payment-complete)
        engine.locationProperty().addListener((obs, oldUrl, newUrl) -> {
            if (newUrl != null && (newUrl.contains("payment-complete") || newUrl.contains("success"))) {
                statusLabel.setText("Verifying with Chapa…");
                verifyAndClose(stage, txRef, cb, null);
            }
        });

        // ── Header bar ───────────────────────────────────────────────
        Label titleLabel = new Label(
            "Chapa Secure Checkout   |   Amount: " + String.format("%.2f ETB", amount)
        );
        titleLabel.setStyle(
            "-fx-text-fill:white;-fx-font-weight:bold;-fx-font-size:14px;"
        );

        Button btnVerify = new Button("✅  I've Completed Payment");
        btnVerify.setStyle(
            "-fx-background-color:#22c55e;-fx-text-fill:white;" +
            "-fx-padding:6 14;-fx-background-radius:6;-fx-font-weight:bold;"
        );
        btnVerify.setOnAction(e -> {
            btnVerify.setText("Verifying…");
            btnVerify.setDisable(true);
            verifyAndClose(stage, txRef, cb, btnVerify);
        });

        Button btnCancel = new Button("✕  Cancel");
        btnCancel.setStyle(
            "-fx-background-color:#ef4444;-fx-text-fill:white;" +
            "-fx-padding:6 14;-fx-background-radius:6;"
        );
        btnCancel.setOnAction(e -> { stage.close(); cb.onFailure(); });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(14, titleLabel, statusLabel, spacer, btnVerify, btnCancel);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color:#0f172a;-fx-padding:12 16;");

        // ── Root layout ──────────────────────────────────────────────
        VBox root = new VBox(header, webView);
        VBox.setVgrow(webView, Priority.ALWAYS);

        Scene scene = new Scene(root, 940, 700);
        stage.setScene(scene);
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        stage.show();
        stage.centerOnScreen();
    }

    // ── Verify in background thread, then close on FX thread ─────────
    private static void verifyAndClose(Stage stage,
                                       String txRef,
                                       PaymentCallback cb,
                                       Button retryBtn) {
        new Thread(() -> {
            boolean ok = ChapaPayment.verify(txRef);
            Platform.runLater(() -> {
                if (ok) {
                    stage.close();
                    cb.onSuccess();
                } else {
                    if (retryBtn != null) {
                        new Alert(Alert.AlertType.WARNING,
                            "Chapa has not confirmed this payment yet.\n" +
                            "Complete the payment on the page, then click the button again."
                        ).show();
                        retryBtn.setText("✅  I've Completed Payment");
                        retryBtn.setDisable(false);
                    }
                }
            });
        }).start();
    }
}
