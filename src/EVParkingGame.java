import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import java.util.HashSet;
import java.util.Set;

public class EVParkingGame {

    private static final int W = 960, H = 660;

    // Car
    private double carX, carY, carAngle, carSpeed;
    private static final double CAR_W = 28, CAR_H = 50;

    // Parking spot
    private static final double SPOT_X = 700, SPOT_Y = 240, SPOT_W = 68, SPOT_H = 110;

    // Input
    private final Set<KeyCode> keys = new HashSet<>();

    // State
    private enum State { MENU, PLAYING, WIN, CRASHED }
    private State state = State.MENU;
    private long startNano;
    private double elapsed;
    private double bestTime = Double.MAX_VALUE;

    // Walls {x, y, w, h}
    private final double[][] walls = {
        {0,    0,    W,   18},
        {0,    H-18, W,   18},
        {0,    0,    18,  H },
        {W-18, 0,    18,  H },
        {120,  120,  180, 18},
        {120,  120,  18,  160},
        {380,  180,  18,  220},
        {530,  100,  18,  130},
        {530,  100,  90,  18},
        {200,  420,  140, 18},
        {600,  420,  120, 18},
        {600,  340,  18,  80},
    };

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("⚡ EV Parking Challenge");

        Canvas canvas = new Canvas(W, H);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane(canvas);
        root.setStyle("-fx-background-color:#0a0a0a;");

        Scene scene = new Scene(root, W, H);
        scene.setOnKeyPressed(e  -> { keys.add(e.getCode()); onKey(e.getCode()); });
        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        reset();

        new AnimationTimer() {
            @Override public void handle(long now) {
                update(now);
                draw(gc, now);
            }
        }.start();

        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        stage.centerOnScreen();
        stage.toFront();
        Platform.runLater(() -> canvas.requestFocus());
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    private void onKey(KeyCode k) {
        if (state == State.MENU && k == KeyCode.SPACE) {
            state = State.PLAYING;
            startNano = System.nanoTime();
        }
        if ((state == State.WIN || state == State.CRASHED) && k == KeyCode.R) {
            reset();
            state = State.PLAYING;
            startNano = System.nanoTime();
        }
    }

    private void reset() {
        carX = 100; carY = 500; carAngle = 0; carSpeed = 0; elapsed = 0;
    }

    // ── Physics ───────────────────────────────────────────────────────────────

    private void update(long now) {
        if (state != State.PLAYING) return;
        elapsed = (now - startNano) / 1_000_000_000.0;

        if (keys.contains(KeyCode.LEFT)  || keys.contains(KeyCode.A)) carAngle -= 2.8;
        if (keys.contains(KeyCode.RIGHT) || keys.contains(KeyCode.D)) carAngle += 2.8;

        if (keys.contains(KeyCode.UP)   || keys.contains(KeyCode.W))
            carSpeed = Math.min(carSpeed + 0.18, 4.5);
        else if (keys.contains(KeyCode.DOWN) || keys.contains(KeyCode.S))
            carSpeed = Math.max(carSpeed - 0.18, -2.7);
        else
            carSpeed *= 0.91;

        double rad = Math.toRadians(carAngle);
        double nx  = carX + Math.sin(rad) * carSpeed;
        double ny  = carY - Math.cos(rad) * carSpeed;

        if (hit(nx, ny)) { state = State.CRASHED; return; }
        carX = nx; carY = ny;

        double cx = SPOT_X + SPOT_W / 2, cy = SPOT_Y + SPOT_H / 2;
        if (Math.abs(carX - cx) < 18 && Math.abs(carY - cy) < 28 && Math.abs(carSpeed) < 0.4) {
            state = State.WIN;
            if (elapsed < bestTime) bestTime = elapsed;
        }
    }

    private boolean hit(double cx, double cy) {
        double rad = Math.toRadians(carAngle);
        double cos = Math.cos(rad), sin = Math.sin(rad);
        double hw = CAR_W / 2, hh = CAR_H / 2;
        double[][] corners = {
            rot( hw,  hh, cos, sin, cx, cy),
            rot(-hw,  hh, cos, sin, cx, cy),
            rot( hw, -hh, cos, sin, cx, cy),
            rot(-hw, -hh, cos, sin, cx, cy),
        };
        for (double[] w : walls)
            for (double[] p : corners)
                if (p[0]>=w[0] && p[0]<=w[0]+w[2] && p[1]>=w[1] && p[1]<=w[1]+w[3]) return true;
        return false;
    }

    private double[] rot(double lx, double ly, double cos, double sin, double cx, double cy) {
        return new double[]{ cx + lx*cos - ly*sin, cy + lx*sin + ly*cos };
    }

    // ── Render ────────────────────────────────────────────────────────────────

    private void draw(GraphicsContext gc, long now) {
        // Background
        gc.setFill(Color.web("#0d0d0d"));
        gc.fillRect(0, 0, W, H);

        // Grid
        gc.setStroke(Color.web("#1a1a1a"));
        gc.setLineWidth(1);
        for (int x = 0; x < W; x += 40) gc.strokeLine(x, 0, x, H);
        for (int y = 0; y < H; y += 40) gc.strokeLine(0, y, W, y);

        // Walls
        for (double[] w : walls) {
            gc.setFill(Color.web("#151515"));
            gc.fillRect(w[0], w[1], w[2], w[3]);
            gc.setStroke(Color.web("#39ff1466"));
            gc.setLineWidth(1.5);
            gc.strokeRect(w[0], w[1], w[2], w[3]);
        }

        // Parking spot pulse
        double pulse = (Math.sin(now / 350_000_000.0) + 1) / 2;
        gc.setFill(Color.rgb(0, 212, 255, 0.08 + pulse * 0.10));
        gc.fillRoundRect(SPOT_X, SPOT_Y, SPOT_W, SPOT_H, 10, 10);
        gc.setStroke(Color.rgb(0, 212, 255, 0.55 + pulse * 0.45));
        gc.setLineWidth(2.5);
        gc.strokeRoundRect(SPOT_X, SPOT_Y, SPOT_W, SPOT_H, 10, 10);

        gc.setFill(Color.web("#00d4ff"));
        gc.setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, 26));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("⚡", SPOT_X + SPOT_W/2, SPOT_Y + SPOT_H/2 + 10);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
        gc.fillText("PARK HERE", SPOT_X + SPOT_W/2, SPOT_Y + SPOT_H - 8);

        // Arrow toward spot
        if (state == State.PLAYING) drawArrow(gc);

        // Car
        if (state != State.MENU) drawCar(gc);

        // HUD
        drawHUD(gc);

        // Overlays
        if      (state == State.MENU)    drawMenu(gc);
        else if (state == State.WIN)     drawOverlay(gc, "⚡ PARKED!", "#39ff14", "Time: " + fmt(bestTime) + "s");
        else if (state == State.CRASHED) drawOverlay(gc, "💥 CRASH!", "#ff3333", "You hit a wall. Press R to retry.");
    }

    private void drawCar(GraphicsContext gc) {
        double glow = Math.abs(carSpeed) / 4.5;

        gc.save();
        gc.translate(carX, carY);
        gc.rotate(carAngle);

        // Shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.40));
        gc.fillOval(-CAR_W/2 + 3, -CAR_H/2 + 5, CAR_W, CAR_H);

        // Body gradient
        LinearGradient body = new LinearGradient(
            -CAR_W/2, 0, CAR_W/2, 0, false, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#1a1a1a")),
            new Stop(0.5, Color.web("#39ff14")),
            new Stop(1, Color.web("#1a1a1a"))
        );
        gc.setFill(body);
        gc.fillRoundRect(-CAR_W/2, -CAR_H/2, CAR_W, CAR_H, 8, 8);

        // Windshield
        gc.setFill(Color.rgb(0, 30, 10, 0.85));
        gc.fillRoundRect(-CAR_W/2+4, -CAR_H/2+7, CAR_W-8, CAR_H*0.4, 4, 4);

        // Headlights
        gc.setFill(Color.rgb(255, 255, 200, 0.70 + glow * 0.30));
        gc.fillOval(-CAR_W/2+2, -CAR_H/2+2, 9, 6);
        gc.fillOval( CAR_W/2-11,-CAR_H/2+2, 9, 6);

        // Brake lights
        gc.setFill(Color.rgb(255, 50, 50, 0.70));
        gc.fillOval(-CAR_W/2+2, CAR_H/2-8, 7, 5);
        gc.fillOval( CAR_W/2-9, CAR_H/2-8, 7, 5);

        // Wheels
        gc.setFill(Color.web("#111111"));
        gc.fillRoundRect(-CAR_W/2-6, -CAR_H/2+6,  6, 14, 3, 3);
        gc.fillRoundRect( CAR_W/2,   -CAR_H/2+6,  6, 14, 3, 3);
        gc.fillRoundRect(-CAR_W/2-6,  CAR_H/2-20, 6, 14, 3, 3);
        gc.fillRoundRect( CAR_W/2,    CAR_H/2-20, 6, 14, 3, 3);

        gc.restore();
    }

    private void drawArrow(GraphicsContext gc) {
        double tx = SPOT_X + SPOT_W/2, ty = SPOT_Y + SPOT_H/2;
        double dist = Math.hypot(tx - carX, ty - carY);
        if (dist < 80) return;
        double angle = Math.toDegrees(Math.atan2(ty - carY, tx - carX));
        gc.save();
        gc.translate(carX, carY);
        gc.rotate(angle);
        gc.setStroke(Color.rgb(0, 212, 255, 0.40));
        gc.setLineWidth(2);
        gc.setLineDashes(6, 4);
        gc.strokeLine(32, 0, Math.min(dist - 40, 80), 0);
        gc.setLineDashes();
        gc.restore();
    }

    private void drawHUD(GraphicsContext gc) {
        // Timer card
        gc.setFill(Color.rgb(17, 17, 17, 0.86));
        gc.fillRoundRect(22, 22, 190, 70, 12, 12);
        gc.setStroke(Color.web("#222222"));
        gc.setLineWidth(1);
        gc.strokeRoundRect(22, 22, 190, 70, 12, 12);

        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#39ff14"));
        gc.fillText("TIME  " + fmt(elapsed) + "s", 38, 50);
        gc.setFill(Color.web("#00d4ff"));
        gc.fillText("BEST  " + (bestTime < Double.MAX_VALUE ? fmt(bestTime)+"s" : "--"), 38, 72);

        // Controls bar
        gc.setFill(Color.rgb(17, 17, 17, 0.78));
        gc.fillRoundRect(22, H - 44, 330, 26, 8, 8);
        gc.setFill(Color.web("#555555"));
        gc.setFont(Font.font("Segoe UI", 11));
        gc.fillText("  ↑↓ / W S  accelerate    ←→ / A D  steer    R  restart", 28, H - 26);

        // Speed bar
        double spd = Math.abs(carSpeed) / 4.5;
        gc.setFill(Color.rgb(17, 17, 17, 0.78));
        gc.fillRoundRect(W-130, 22, 108, 22, 6, 6);
        gc.setFill(spd > 0.7 ? Color.web("#ff3333") : Color.web("#39ff14"));
        if (spd > 0) gc.fillRoundRect(W-128, 24, Math.max(1, spd*104), 18, 4, 4);
        gc.setFill(Color.web("#888888"));
        gc.setFont(Font.font("Segoe UI", 10));
        gc.setTextAlign(TextAlignment.RIGHT);
        gc.fillText("SPEED", W - 24, 38);
    }

    private void drawMenu(GraphicsContext gc) {
        gc.setFill(Color.rgb(0, 0, 0, 0.82));
        gc.fillRect(0, 0, W, H);

        gc.setFill(Color.web("#111111"));
        gc.fillRoundRect(W/2-240, H/2-130, 480, 260, 20, 20);
        gc.setStroke(Color.web("#39ff14"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(W/2-240, H/2-130, 480, 260, 20, 20);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 38));
        gc.setFill(Color.web("#39ff14"));
        gc.fillText("⚡ EV PARKING", W/2, H/2-60);

        gc.setFont(Font.font("Segoe UI", 15));
        gc.setFill(Color.web("#888888"));
        gc.fillText("Drive your EV into the charging spot", W/2, H/2-22);
        gc.fillText("without hitting any walls", W/2, H/2+5);

        gc.setFill(Color.web("#222222"));
        gc.fillRoundRect(W/2-110, H/2+38, 220, 46, 10, 10);
        gc.setStroke(Color.web("#39ff14"));
        gc.strokeRoundRect(W/2-110, H/2+38, 220, 46, 10, 10);
        gc.setFill(Color.web("#39ff14"));
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 16));
        gc.fillText("PRESS SPACE TO START", W/2, H/2+67);
    }

    private void drawOverlay(GraphicsContext gc, String title, String color, String sub) {
        gc.setFill(Color.rgb(0, 0, 0, 0.78));
        gc.fillRect(0, 0, W, H);

        gc.setFill(Color.web("#111111"));
        gc.fillRoundRect(W/2-220, H/2-100, 440, 200, 18, 18);
        gc.setStroke(Color.web(color));
        gc.setLineWidth(2);
        gc.strokeRoundRect(W/2-220, H/2-100, 440, 200, 18, 18);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 36));
        gc.setFill(Color.web(color));
        gc.fillText(title, W/2, H/2-30);

        gc.setFont(Font.font("Segoe UI", 15));
        gc.setFill(Color.web("#aaaaaa"));
        gc.fillText(sub, W/2, H/2+10);

        gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
        gc.setFill(Color.web("#555555"));
        gc.fillText("Press R to play again", W/2, H/2+55);
    }

    private String fmt(double t) {
        return t == Double.MAX_VALUE ? "--" : String.format("%.1f", t);
    }
}
