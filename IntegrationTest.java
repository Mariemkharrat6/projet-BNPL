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

/**
 * Tests d'intégration complets pour l'API REST BNPL
 * Architecture conforme TP3 - REST uniquement
 *
 * Tests:
 * 1. Inscription utilisateur
 * 2. Connexion et JWT
 * 3. Vérification éligibilité
 * 4. Création paiement
 * 5. Gestion notifications
 * 6. Mise à jour crédit
 */
public class IntegrationTest {
    private static final String BASE_URL = "http://localhost:8080/bnpl/api";
    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    // Variables partagées entre les tests
    private static String jwtToken;
    private static Long userId;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║   🧪 TESTS D'INTÉGRATION - BUY NOW PAY LATER            ║");
        System.out.println("║   Architecture REST conforme TP3                         ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");

        int totalTests = 0;
        int passedTests = 0;

        try {
            // Test 1: Inscription
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("📝 TEST 1: INSCRIPTION UTILISATEUR");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            totalTests++;
            if (testInscription()) {
                passedTests++;
                System.out.println("✅ Test 1 RÉUSSI\n");
            } else {
                System.out.println("❌ Test 1 ÉCHOUÉ\n");
            }

            // Test 2: Connexion
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("🔐 TEST 2: CONNEXION ET JWT");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            totalTests++;
            if (testConnexion()) {
                passedTests++;
                System.out.println("✅ Test 2 RÉUSSI\n");
            } else {
                System.out.println("❌ Test 2 ÉCHOUÉ\n");
                return; // Arrêter si pas de token
            }

            // Test 3: Vérifier éligibilité
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("💳 TEST 3: VÉRIFICATION ÉLIGIBILITÉ");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            totalTests++;
            if (testEligibilite()) {
                passedTests++;
                System.out.println("✅ Test 3 RÉUSSI\n");
            } else {
                System.out.println("❌ Test 3 ÉCHOUÉ\n");
            }

            // Test 4: Informations crédit
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("💰 TEST 4: INFORMATIONS CRÉDIT");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            totalTests++;
            if (testCreditInfo()) {
                passedTests++;
                System.out.println("✅ Test 4 RÉUSSI\n");
            } else {
                System.out.println("❌ Test 4 ÉCHOUÉ\n");
            }

            // Test 5: Créer un paiement
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("💵 TEST 5: CRÉATION PAIEMENT");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            totalTests++;
            if (testCreerPaiement()) {
                passedTests++;
                System.out.println("✅ Test 5 RÉUSSI\n");
            } else {
                System.out.println("❌ Test 5 ÉCHOUÉ\n");
            }

            // Test 6: Liste des paiements
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("📋 TEST 6: LISTE DES PAIEMENTS");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            totalTests++;
            if (testListePaiements()) {
                passedTests++;
                System.out.println("✅ Test 6 RÉUSSI\n");
            } else {
                System.out.println("❌ Test 6 ÉCHOUÉ\n");
            }

            // Test 7: Notifications
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            System.out.println("🔔 TEST 7: NOTIFICATIONS");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            totalTests++;
            if (testNotifications()) {
                passedTests++;
                System.out.println("✅ Test 7 RÉUSSI\n");
            } else {
                System.out.println("❌ Test 7 ÉCHOUÉ\n");
            }

            // Résumé des tests
            System.out.println("\n╔══════════════════════════════════════════════════════════╗");
            System.out.println("║                  RÉSUMÉ DES TESTS                        ║");
            System.out.println("╠══════════════════════════════════════════════════════════╣");
            System.out.printf("║  Tests réussis:  %d / %d                                  ║%n", passedTests, totalTests);
            System.out.printf("║  Taux de succès: %.0f%%                                    ║%n", (passedTests * 100.0 / totalTests));
            System.out.println("╚══════════════════════════════════════════════════════════╝");

            if (passedTests == totalTests) {
                System.out.println("\n🎉 TOUS LES TESTS SONT RÉUSSIS!");
            } else {
                System.out.println("\n⚠️  Certains tests ont échoué. Vérifier les logs ci-dessus.");
            }

        } catch (Exception e) {
            System.err.println("\n❌ ERREUR FATALE lors des tests: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ========================================
    // TESTS INDIVIDUELS
    // ========================================

    private static boolean testInscription() {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("email", "test" + System.currentTimeMillis() + "@example.com");
            body.put("passwordHash", "password123");
            body.put("fullName", "Test User");
            body.put("phoneNumber", "+33612345678");

            String response = post("/users/register", body, null);
            System.out.println("Réponse: " + response);

            // Extraire userId
            Map<String, Object> responseMap = mapper.readValue(response, Map.class);
            if (responseMap.get("success").equals(true)) {
                Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
                userId = ((Number) data.get("id")).longValue();
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return false;
        }
    }

    private static boolean testConnexion() {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("email", "test@example.com");
            body.put("password", "password123");

            String response = post("/users/login", body, null);
            System.out.println("Réponse: " + response);

            Map<String, Object> responseMap = mapper.readValue(response, Map.class);
            if (responseMap.get("success").equals(true)) {
                Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
                jwtToken = (String) data.get("token");
                userId = ((Number) data.get("userId")).longValue();
                System.out.println("✅ Token JWT: " + jwtToken.substring(0, 20) + "...");
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return false;
        }
    }

    private static boolean testEligibilite() {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("userId", userId);
            body.put("email", "test@example.com");
            body.put("requestedAmount", 500.0);

            String response = post("/eligibilite/verify", body, jwtToken);
            System.out.println("Réponse: " + response);

            Map<String, Object> responseMap = mapper.readValue(response, Map.class);
            return responseMap.get("success").equals(true);
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return false;
        }
    }

    private static boolean testCreditInfo() {
        try {
            String response = get("/users/" + userId + "/credit", jwtToken);
            System.out.println("Réponse: " + response);

            Map<String, Object> responseMap = mapper.readValue(response, Map.class);
            return responseMap.get("success").equals(true);
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return false;
        }
    }

    private static boolean testCreerPaiement() {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("userId", userId);
            body.put("amount", 100.0);
            body.put("paymentMethod", "CREDIT_CARD");
            body.put("dueDate", LocalDateTime.now().plusDays(30).toString());

            String response = post("/payments", body, jwtToken);
            System.out.println("Réponse: " + response);

            Map<String, Object> responseMap = mapper.readValue(response, Map.class);
            return responseMap.get("success").equals(true);
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return false;
        }
    }

    private static boolean testListePaiements() {
        try {
            String response = get("/payments/user/" + userId, jwtToken);
            System.out.println("Réponse: " + response);

            Map<String, Object> responseMap = mapper.readValue(response, Map.class);
            return responseMap.get("success").equals(true);
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return false;
        }
    }

    private static boolean testNotifications() {
        try {
            String response = get("/notifications/user/" + userId, jwtToken);
            System.out.println("Réponse: " + response);

            Map<String, Object> responseMap = mapper.readValue(response, Map.class);
            return responseMap.get("success").equals(true);
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            return false;
        }
    }

    // ========================================
    // MÉTHODES HTTP
    // ========================================

    private static String get(String endpoint, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .GET();

        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        HttpRequest request = builder.build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return formatJson(response.body());
    }

    private static String post(String endpoint, Map<String, Object> body, String token) throws Exception {
        String jsonBody = mapper.writeValueAsString(body);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody));

        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        HttpRequest request = builder.build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return formatJson(response.body());
    }

    private static String formatJson(String json) throws Exception {
        Object obj = mapper.readValue(json, Object.class);
        return mapper.writeValueAsString(obj);
    }
}
