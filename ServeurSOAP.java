package com.bnpl.soap.serveur;

import com.bnpl.soap.service.EligibiliteServiceImpl;
import jakarta.xml.ws.Endpoint;

/**
 * Serveur SOAP pour le service d'éligibilité BNPL
 * Peut être démarré de manière standalone ou intégré
 */
public class ServeurSOAP {
    private static final String SOAP_URL = "http://localhost:8081/bnpl/ws/eligibilite";
    private static Endpoint endpoint;

    /**
     * Méthode main pour démarrer le serveur SOAP seul
     */
    public static void main(String[] args) {
        try {
            System.out.println("===========================================");
            System.out.println("Service SOAP BNPL Éligibilité");
            System.out.println("===========================================");

            endpoint = startService();

            if (endpoint != null && endpoint.isPublished()) {
                System.out.println("✅ Service démarré avec succès");
                System.out.println("URL du service: " + SOAP_URL);
                System.out.println("WSDL disponible: " + SOAP_URL + "?wsdl");
                System.out.println("===========================================");
                System.out.println("Appuyez sur CTRL+C pour arrêter");

                // Garder le serveur en vie
                Thread.currentThread().join();
            } else {
                System.err.println("❌ Échec du démarrage du service");
                System.exit(1);
            }

        } catch (InterruptedException e) {
            System.out.println("\n⚠️  Serveur SOAP interrompu");
            Thread.currentThread().interrupt();
            stopService();
        } catch (Exception e) {
            System.err.println("❌ Erreur lors du démarrage: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Démarre le service SOAP (appelé par BnplApplication)
     */
    public static Endpoint startService() {
        try {
            if (endpoint != null && endpoint.isPublished()) {
                System.out.println("⚠️  Service SOAP déjà démarré");
                return endpoint;
            }

            EligibiliteServiceImpl service = new EligibiliteServiceImpl();
            endpoint = Endpoint.publish(SOAP_URL, service);

            System.out.println("✅ Service SOAP publié sur: " + SOAP_URL);
            return endpoint;

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la publication du service SOAP: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Arrête le service SOAP
     */
    public static void stopService() {
        if (endpoint != null && endpoint.isPublished()) {
            endpoint.stop();
            System.out.println("✅ Service SOAP arrêté");
            endpoint = null;
        }
    }

    /**
     * Vérifie si le service est actif
     */
    public static boolean isRunning() {
        return endpoint != null && endpoint.isPublished();
    }
}
