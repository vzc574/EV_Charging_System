import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ImageGenerator {

    public static void main(String[] args) throws Exception {
        String dir = "src/resources/";

        // Interface banners
        createBanner(dir + "admin_header.png",  800, 120, 0x0f172a, 0x0369a1, "ADMIN CENTER");
        createBanner(dir + "driver_car.png",    800, 150, 0x0f172a, 0x166534, "DRIVER DASHBOARD");
        createBanner(dir + "owner_station.png", 800, 150, 0x0f172a, 0x7e22ce, "OWNER STATION PORTAL");

        // Section 1: EV Basics — sky blue
        createTopic(dir + "topic_01.png", "01", "What is an Electric Vehicle?",    0x0f172a, 0x0ea5e9);
        createTopic(dir + "topic_02.png", "02", "How an EV Moves",                 0x0f172a, 0x0ea5e9);
        createTopic(dir + "topic_03.png", "03", "Types of Electric Vehicles",      0x0f172a, 0x0ea5e9);
        createTopic(dir + "topic_04.png", "04", "Environmental Impact",            0x0f172a, 0x0ea5e9);
        createTopic(dir + "topic_05.png", "05", "Brief History of Electric Cars",  0x0f172a, 0x0ea5e9);

        // Section 2: Core Technology — purple
        createTopic(dir + "topic_06.png", "06", "The Electric Motor",              0x0f172a, 0x8b5cf6);
        createTopic(dir + "topic_07.png", "07", "Battery Chemistry: Lithium-Ion",  0x0f172a, 0x8b5cf6);
        createTopic(dir + "topic_08.png", "08", "The Inverter and Controller",     0x0f172a, 0x8b5cf6);
        createTopic(dir + "topic_09.png", "09", "Regenerative Braking",            0x0f172a, 0x8b5cf6);
        createTopic(dir + "topic_10.png", "10", "Thermal Management Systems",      0x0f172a, 0x8b5cf6);

        // Section 3: Charging — green
        createTopic(dir + "topic_11.png", "11", "Level 1 Charging (The Slow Way)", 0x0f172a, 0x22c55e);
        createTopic(dir + "topic_12.png", "12", "Level 2 Charging (Home & Office)",0x0f172a, 0x22c55e);
        createTopic(dir + "topic_13.png", "13", "Level 3: DC Fast Charging",       0x0f172a, 0x22c55e);
        createTopic(dir + "topic_14.png", "14", "Charging Connectors (CCS, Type 2, GB/T)", 0x0f172a, 0x22c55e);
        createTopic(dir + "topic_15.png", "15", "Factors Affecting Charging Speed",0x0f172a, 0x22c55e);

        // Section 4: Ownership — orange
        createTopic(dir + "topic_16.png", "16", "Total Cost of Ownership (TCO)",   0x0f172a, 0xf97316);
        createTopic(dir + "topic_17.png", "17", "Simplified Maintenance",          0x0f172a, 0xf97316);
        createTopic(dir + "topic_18.png", "18", "Battery Degradation & Health",    0x0f172a, 0xf97316);
        createTopic(dir + "topic_19.png", "19", "Special Tires for EVs",           0x0f172a, 0xf97316);
        createTopic(dir + "topic_20.png", "20", "Efficient Driving Techniques",    0x0f172a, 0xf97316);

        // Section 5: Safety — red
        createTopic(dir + "topic_21.png", "21", "EV Safety & High Voltage",        0x0f172a, 0xef4444);
        createTopic(dir + "topic_22.png", "22", "Dealing with Range Anxiety",      0x0f172a, 0xef4444);
        createTopic(dir + "topic_23.png", "23", "Cold & Hot Weather Impact",       0x0f172a, 0xef4444);
        createTopic(dir + "topic_24.png", "24", "Myth: EVs are More Likely to Catch Fire", 0x0f172a, 0xef4444);
        createTopic(dir + "topic_25.png", "25", "Limitation: Initial Purchase Price", 0x0f172a, 0xef4444);

        // Section 6: Ethiopia — gold
        createTopic(dir + "topic_26.png", "26", "Why Ethiopia is Perfect for EVs", 0x0f172a, 0xeab308);
        createTopic(dir + "topic_27.png", "27", "Current Government Incentives",   0x0f172a, 0xeab308);
        createTopic(dir + "topic_28.png", "28", "Charging in Ethiopia: Status & Future", 0x0f172a, 0xeab308);
        createTopic(dir + "topic_29.png", "29", "Popular Models in the Local Market", 0x0f172a, 0xeab308);
        createTopic(dir + "topic_30.png", "30", "Solar Power Integration",         0x0f172a, 0xeab308);

        System.out.println("\nDone! 33 images saved to: " + new File(dir).getAbsolutePath());
    }

    private static void createBanner(String path, int w, int h, int bg, int accent, String label) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = setup(img);

        Color bgColor  = new Color(bg);
        Color accColor = new Color(accent);

        // gradient background
        g.setPaint(new GradientPaint(0, 0, bgColor, w, h, accColor.darker()));
        g.fillRect(0, 0, w, h);

        // subtle diagonal lines
        g.setColor(new Color(255, 255, 255, 18));
        g.setStroke(new BasicStroke(1));
        for (int i = -h; i < w; i += 35) {
            g.drawLine(i, 0, i + h, h);
        }

        // bottom accent bar
        g.setColor(accColor);
        g.fillRect(0, h - 5, w, 5);

        // left accent strip
        g.fillRect(0, 0, 6, h);

        // label
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 28));
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - fm.stringWidth(label)) / 2;
        int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
        // subtle shadow
        g.setColor(new Color(0, 0, 0, 80));
        g.drawString(label, tx + 2, ty + 2);
        g.setColor(Color.WHITE);
        g.drawString(label, tx, ty);

        g.dispose();
        ImageIO.write(img, "png", new File(path));
        System.out.println("  Created: " + path);
    }

    private static void createTopic(String path, String num, String topic, int bg, int accent) throws Exception {
        int w = 800, h = 200;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = setup(img);

        Color bgColor  = new Color(bg);
        Color accColor = new Color(accent);

        // dark background
        g.setColor(bgColor);
        g.fillRect(0, 0, w, h);

        // right-side accent glow
        g.setPaint(new GradientPaint(w / 2, 0, new Color(0, 0, 0, 0), w, h,
                new Color(accColor.getRed(), accColor.getGreen(), accColor.getBlue(), 70)));
        g.fillRect(0, 0, w, h);

        // border
        g.setColor(accColor);
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(8, 8, w - 17, h - 17, 12, 12);

        // number badge
        g.setColor(accColor);
        g.fillRoundRect(22, 20, 58, 38, 8, 8);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 19));
        FontMetrics fmNum = g.getFontMetrics();
        g.drawString(num, 22 + (58 - fmNum.stringWidth(num)) / 2, 20 + fmNum.getAscent() + 4);

        // section label
        g.setColor(accColor);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("EV EDUCATION HUB  •  ETHIOPIA EV NETWORK", 92, 44);

        // main topic text
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 23));
        FontMetrics fm = g.getFontMetrics();
        drawWrapped(g, fm, topic, 92, w - 30, h);

        g.dispose();
        ImageIO.write(img, "png", new File(path));
        System.out.println("  Created: " + path);
    }

    private static void drawWrapped(Graphics2D g, FontMetrics fm, String text, int x, int maxX, int h) {
        int usable = maxX - x;
        if (fm.stringWidth(text) <= usable) {
            g.drawString(text, x + (usable - fm.stringWidth(text)) / 2, h / 2 + fm.getAscent() / 2 + 10);
        } else {
            int split = text.lastIndexOf(' ', text.length() / 2);
            if (split < 0) split = text.length() / 2;
            String l1 = text.substring(0, split).trim();
            String l2 = text.substring(split).trim();
            g.drawString(l1, x + (usable - fm.stringWidth(l1)) / 2, h / 2 - 2);
            g.drawString(l2, x + (usable - fm.stringWidth(l2)) / 2, h / 2 + fm.getAscent() + 4);
        }
    }

    private static Graphics2D setup(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,         RenderingHints.VALUE_RENDER_QUALITY);
        return g;
    }
}
