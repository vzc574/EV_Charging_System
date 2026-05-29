import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

/**
 * Chapa payment gateway client.
 * Get your secret key at https://dashboard.chapa.co
 */
public class ChapaPayment {

    static final String SECRET_KEY = "CHASECK_TEST-9TA9WcklvKFads3RHEa1GsnOcAfK9VXiuCjy056LhrTY7BNt7MsIgQIk";

    private static final String BASE = "https://api.chapa.co/v1";

    // ------------------------------------------------------------------
    // Result object returned by initialize()
    // ------------------------------------------------------------------
    public static class PaymentInit {
        public final String checkoutUrl;
        public final String txRef;

        PaymentInit(String checkoutUrl, String txRef) {
            this.checkoutUrl = checkoutUrl;
            this.txRef       = txRef;
        }
    }

    // ------------------------------------------------------------------
    // Initialize a new payment — returns null if network/key fails
    // ------------------------------------------------------------------
    public static PaymentInit initialize(String email,
                                         String firstName,
                                         String lastName,
                                         double amount,
                                         String description) {

        String txRef = "ev-" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);

        String body = "{"
            + "\"amount\":\""         + String.format("%.2f", amount)  + "\","
            + "\"currency\":\"ETB\","
            + "\"email\":\""          + email                           + "\","
            + "\"first_name\":\""     + firstName                       + "\","
            + "\"last_name\":\""      + lastName                        + "\","
            + "\"phone_number\":\"0911000000\","
            + "\"tx_ref\":\""         + txRef                           + "\","
            + "\"return_url\":\"https://ethiopia-ev.app/payment-complete\","
            + "\"callback_url\":\"https://ethiopia-ev.app/webhook\","
            + "\"customization[title]\":\"Ethiopia EV Network\","
            + "\"customization[description]\":\"" + description.replace("\"", "'") + "\""
            + "}";

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/transaction/initialize"))
                .header("Authorization",  "Bearer " + SECRET_KEY)
                .header("Content-Type",   "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            String json = resp.body();

            if (json.contains("checkout_url")) {
                return new PaymentInit(extractJson(json, "checkout_url"), txRef);
            }

            System.err.println("[Chapa] Init failed: " + json);

        } catch (Exception ex) {
            System.err.println("[Chapa] Network error: " + ex.getMessage());
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Verify a transaction — returns true if Chapa confirms success
    // ------------------------------------------------------------------
    public static boolean verify(String txRef) {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/transaction/verify/" + txRef))
                .header("Authorization", "Bearer " + SECRET_KEY)
                .GET()
                .build();

            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            return resp.body().contains("\"status\":\"success\"");

        } catch (Exception ex) {
            System.err.println("[Chapa] Verify error: " + ex.getMessage());
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Simple JSON field extractor (avoids adding a JSON library dependency)
    // ------------------------------------------------------------------
    static String extractJson(String json, String key) {
        String marker = "\"" + key + "\":";
        int idx = json.indexOf(marker);
        if (idx < 0) return "";

        int start = idx + marker.length();
        while (start < json.length() && json.charAt(start) == ' ') start++;
        if (start >= json.length() || json.charAt(start) != '"') return "";

        start++; // skip opening quote
        int end = json.indexOf('"', start);
        if (end < 0) return "";

        return json.substring(start, end).replace("\\/", "/");
    }
}
