package com.bnpl.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class RestClient {

    private static final String BASE_URL = "http://localhost:8080/bnpl/api";
    private static final HttpClient client = HttpClient.newHttpClient();

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static void main(String[] args) {
        try {
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║   🧪 CLIENT REST - BUY NOW PAY LATER                  ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝\n");

            // Test 1: Inscription
            System.out.println("📝 TEST 1: INSCRIPTION D'UN UTILISATEUR");
            String registrationResponse = register(
                    "john.doe@example.com",
                    "password123",
                    "John Doe",
                    "+33612345678"
            );
            System.out.println(registrationResponse + "\n");

            // Test 2: Connexion
            System.out.println("🔐 TEST 2: CONNEXION");
            String loginResponse = login("john.doe@example.com", "password123");
            System.out.println(loginResponse + "\n");

            // Extraction du token et userId
            Map<String, Object> loginData = extractData(loginResponse);
            if (loginData == null) {
                throw new RuntimeException("Impossible d'extraire le token !");
            }

            String token = (String) loginData.get("token");
            Integer userId = (Integer) loginData.get("userId");

            // Test 3: User info
            System.out.println("👤 TEST 3: INFORMATIONS UTILISATEUR");
            System.out.println(getUser(userId, token) + "\n");

            // Test 4: Crédit
            System.out.println("💳 TEST 4: INFORMATIONS CRÉDIT");
            System.out.println(getCreditInfo(userId, token) + "\n");

            // Test 5: Paiement
            System.out.println("💰 TEST 5: CRÉER UN PAIEMENT");
            System.out.println(createPayment(userId, 100.0, "BNPL", token) + "\n");

            // Test 6: Liste des paiements
            System.out.println("📋 TEST 6: LISTE DES PAIEMENTS");
            System.out.println(getUserPayments(userId, token) + "\n");

            // Test 7: Notifications
            System.out.println("🔔 TEST 7: NOTIFICATIONS");
            System.out.println(getUserNotifications(userId, token) + "\n");

            System.out.println("✅ TOUS LES TESTS REST ONT ÉTÉ EXÉCUTÉS AVEC SUCCÈS!");

        } catch (Exception e) {
            System.err.println("❌ Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ------------------------- REST METHODS -----------------------------

    private static String register(String email, String password, String fullName, String phoneNumber)
            throws Exception {

        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);     // Correction: passwordHash → password
        body.put("fullName", fullName);
        body.put("phoneNumber", phoneNumber);

        return post("/users/register", body, null);
    }

    private static String login(String email, String password) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        return post("/users/login", body, null);
    }

    private static String getUser(Integer userId, String token) throws Exception {
        return get("/users/" + userId, token);
    }

    private static String getCreditInfo(Integer userId, String token) throws Exception {
        return get("/users/" + userId + "/credit", token);
    }

    private static String createPayment(Integer userId, double amount, String method, String token)
            throws Exception {

        Map<String, Object> body = new HashMap<>();
        body.put("userId", userId);
        body.put("amount", amount);
        body.put("paymentMethod", method);
        body.put("dueDate", LocalDateTime.now().plusDays(30).toString());

        return post("/payments", body, token);
    }

    private static String getUserPayments(Integer userId, String token) throws Exception {
        return get("/payments/user/" + userId, token);
    }

    private static String getUserNotifications(Integer userId, String token) throws Exception {
        return get("/notifications/user/" + userId, token);
    }

    // ------------------------ GENERIC REST CALLS --------------------------

    private static String get(String endpoint, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Accept", "application/json")
                .GET();

        if (token != null) builder.header("Authorization", "Bearer " + token);

        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());

        return handleResponse(response);
    }

    private static String post(String endpoint, Map<String, Object> body, String token)
            throws Exception {

        String jsonBody = mapper.writeValueAsString(body);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody));

        if (token != null) builder.header("Authorization", "Bearer " + token);

        HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());

        return handleResponse(response);
    }

    private static String handleResponse(HttpResponse<String> response) throws Exception {
        int status = response.statusCode();

        if (status >= 200 && status < 300) {
            String body = response.body();
            if (body == null || body.isEmpty()) return "{}";
            return formatJson(body);
        } else {
            throw new RuntimeException("Erreur HTTP " + status + " : " + response.body());
        }
    }

    private static String formatJson(String json) throws Exception {
        Object obj = mapper.readValue(json, Object.class);
        return mapper.writeValueAsString(obj);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> extractData(String json) throws Exception {
        Map<String, Object> response = mapper.readValue(json, Map.class);
        if (!response.containsKey("data")) return null;
        return (Map<String, Object>) response.get("data");
    }
}
