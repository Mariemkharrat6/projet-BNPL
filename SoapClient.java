package com.bnpl.client;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

public class SoapClient {
    private static final String SOAP_URL = "http://localhost:8081/bnpl/ws/eligibilite";

    public static void main(String[] args) {
        try {
            System.out.println("╔═══════════════════════════════════════════════════════╗");
            System.out.println("║   🧪 CLIENT SOAP - BUY NOW PAY LATER                  ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝\n");

            // D'abord, simuler un token (dans un vrai cas, obtenir via REST)
            String fakeToken = "eyJhbGciOiJIUzUxMiJ9.test.token";

            // Test 1: Vérifier éligibilité
            System.out.println("✅ TEST 1: VÉRIFIER ÉLIGIBILITÉ");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            String verifierRequest = createVerifierEligibiliteRequest(
                    1L,
                    "john.doe@example.com",
                    "John Doe",
                    "+33612345678",
                    1500.0,
                    fakeToken
            );
            String verifierResponse = sendSoapRequest(verifierRequest);
            System.out.println("Requête SOAP:");
            System.out.println(verifierRequest);
            System.out.println("\nRéponse SOAP:");
            System.out.println(verifierResponse);
            System.out.println();

            // Test 2: Calculer limite crédit
            System.out.println("💰 TEST 2: CALCULER LIMITE CRÉDIT");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            String calculerRequest = createCalculerLimiteCreditRequest(1L, fakeToken);
            String calculerResponse = sendSoapRequest(calculerRequest);
            System.out.println("Requête SOAP:");
            System.out.println(calculerRequest);
            System.out.println("\nRéponse SOAP:");
            System.out.println(calculerResponse);
            System.out.println();

            // Test 3: Vérifier statut éligibilité
            System.out.println("📊 TEST 3: VÉRIFIER STATUT ÉLIGIBILITÉ");
            System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            String statutRequest = createVerifierStatutRequest(1L, fakeToken);
            String statutResponse = sendSoapRequest(statutRequest);
            System.out.println("Requête SOAP:");
            System.out.println(statutRequest);
            System.out.println("\nRéponse SOAP:");
            System.out.println(statutResponse);
            System.out.println();

            System.out.println("✅ TOUS LES TESTS SOAP ONT ÉTÉ EXÉCUTÉS!");
            System.out.println("\n📝 NOTE: Utilisez SoapUI pour des tests complets avec WSDL:");
            System.out.println("   WSDL: " + SOAP_URL + "?wsdl");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors des tests SOAP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String createVerifierEligibiliteRequest(
            Long userId, String email, String fullName,
            String phoneNumber, double requestedAmount, String token) {
        return """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:soap="http://soap.bnpl.com/">
               <soapenv:Header/>
               <soapenv:Body>
                  <soap:verifierEligibilite>
                     <userId>%d</userId>
                     <email>%s</email>
                     <fullName>%s</fullName>
                     <phoneNumber>%s</phoneNumber>
                     <requestedAmount>%.2f</requestedAmount>
                     <authToken>%s</authToken>
                  </soap:verifierEligibilite>
               </soapenv:Body>
            </soapenv:Envelope>
            """.formatted(userId, email, fullName, phoneNumber, requestedAmount, token);
    }

    private static String createCalculerLimiteCreditRequest(Long userId, String token) {
        return """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:soap="http://soap.bnpl.com/">
               <soapenv:Header/>
               <soapenv:Body>
                  <soap:calculerLimiteCredit>
                     <userId>%d</userId>
                     <authToken>%s</authToken>
                  </soap:calculerLimiteCredit>
               </soapenv:Body>
            </soapenv:Envelope>
            """.formatted(userId, token);
    }

    private static String createVerifierStatutRequest(Long userId, String token) {
        return """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                              xmlns:soap="http://soap.bnpl.com/">
               <soapenv:Header/>
               <soapenv:Body>
                  <soap:verifierStatutEligibilite>
                     <userId>%d</userId>
                     <authToken>%s</authToken>
                  </soap:verifierStatutEligibilite>
               </soapenv:Body>
            </soapenv:Envelope>
            """.formatted(userId, token);
    }

    private static String sendSoapRequest(String soapRequest) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)
                URI.create(SOAP_URL).toURL().openConnection();

        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        connection.setRequestProperty("SOAPAction", "");
        connection.setDoOutput(true);

        // Envoyer la requête
        try (OutputStream os = connection.getOutputStream()) {
            byte[] input = soapRequest.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        // Lire la réponse
        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            return new String(connection.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } else {
            return "Erreur HTTP " + responseCode + ": " +
                    new String(connection.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
