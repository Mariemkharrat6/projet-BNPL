package com.bnpl;

import com.bnpl.dao.DatabaseConnection;
import com.bnpl.soap.serveur.ServeurSOAP;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;

/**
 * Classe principale pour lancer l'application BNPL
 * Lance à la fois le serveur REST (Jersey) et SOAP (JAX-WS)
 *
 * Exécution: java -jar bnpl.jar
 * ou: mvn exec:java -Dexec.mainClass="com.bnpl.BnplApplication"
 */
public class BnplApplication {

    // Configuration des URLs
    private static final String REST_BASE_URI = "http://localhost:8080/bnpl/";
    private static final String SOAP_URL = "http://localhost:8081/bnpl/ws/eligibilite";

    private static HttpServer restServer;

    public static void main(String[] args) {
        try {
            System.out.println("╔══════════════════════════════════════════════════════════╗");
            System.out.println("║          🛍️  BUY NOW PAY LATER - BNPL                   ║");
            System.out.println("║          Architecture REST + SOAP                        ║");
            System.out.println("╚══════════════════════════════════════════════════════════╝\n");

            // 1. Initialiser la base de données
            System.out.println("📊 Initialisation de la base de données H2...");
            initializeDatabase();
            System.out.println("✅ Base de données initialisée\n");

            // 2. Démarrer le serveur REST
            System.out.println("🌐 Démarrage du serveur REST (Jersey)...");
            startRestServer();
            System.out.println("✅ Serveur REST démarré sur: " + REST_BASE_URI);
            System.out.println("   API disponible: " + REST_BASE_URI + "api/\n");

            // 3. Démarrer le serveur SOAP
            System.out.println("🧼 Démarrage du serveur SOAP (JAX-WS)...");
            startSoapServer();
            System.out.println("✅ Serveur SOAP démarré sur: " + SOAP_URL);
            System.out.println("   WSDL disponible: " + SOAP_URL + "?wsdl\n");

            // 4. Afficher les informations
            printApplicationInfo();

            // 5. Attendre la commande d'arrêt
            System.out.println("\n▶️  L'application est démarrée!");
            System.out.println("⏹️  Appuyez sur ENTRÉE pour arrêter...\n");

            // Attendre la saisie utilisateur
            System.in.read();

            // 6. Arrêter les serveurs
            shutdown();

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du démarrage de l'application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    /**
     * Initialise la base de données H2
     */
    private static void initializeDatabase() {
        try {
            // La simple référence à DatabaseConnection initialise la DB
            boolean healthy = DatabaseConnection.isHealthy();
            if (healthy) {
                System.out.println("   ✓ Connexion à la base de données: OK");
                System.out.println("   ✓ " + DatabaseConnection.getPoolStats());
            } else {
                throw new RuntimeException("La base de données n'est pas accessible");
            }
        } catch (Exception e) {
            throw new RuntimeException("Échec de l'initialisation de la base de données", e);
        }
    }

    /**
     * Démarre le serveur REST avec Jersey et Grizzly
     */
    private static void startRestServer() {
        try {
            // Configuration de Jersey
            final ResourceConfig rc = new ResourceConfig()
                    .packages("com.bnpl.rest.resource")
                    .packages("com.bnpl.filter")
                    .register(com.bnpl.rest.RestApplication.JacksonConfig.class);

            // Créer et démarrer le serveur Grizzly
            restServer = GrizzlyHttpServerFactory.createHttpServer(
                    URI.create(REST_BASE_URI), rc);

        } catch (Exception e) {
            throw new RuntimeException("Échec du démarrage du serveur REST", e);
        }
    }

    /**
     * Démarre le serveur SOAP
     */
    private static void startSoapServer() {
        try {
            jakarta.xml.ws.Endpoint endpoint = ServeurSOAP.startService();
            if (endpoint != null && endpoint.isPublished()) {
                System.out.println("   ✓ Service SOAP publié avec succès");
            } else {
                throw new RuntimeException("Le service SOAP n'a pas pu être publié");
            }
        } catch (Exception e) {
            throw new RuntimeException("Échec du démarrage du serveur SOAP", e);
        }
    }

    /**
     * Affiche les informations de l'application
     */
    private static void printApplicationInfo() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                  INFORMATIONS SERVICE                    ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.println("║                                                          ║");
        System.out.println("║  📡 API REST (JAX-RS + Jersey)                          ║");
        System.out.println("║     Base URL: " + REST_BASE_URI + "api/                    ║");
        System.out.println("║                                                          ║");
        System.out.println("║     Endpoints:                                           ║");
        System.out.println("║     • POST /api/users/register - Inscription             ║");
        System.out.println("║     • POST /api/users/login - Connexion                  ║");
        System.out.println("║     • GET  /api/users/{id} - Info utilisateur            ║");
        System.out.println("║     • POST /api/payments - Créer paiement                ║");
        System.out.println("║     • GET  /api/notifications/user/{id} - Notifications  ║");
        System.out.println("║     • POST /api/eligibilite/verify - Éligibilité         ║");
        System.out.println("║                                                          ║");
        System.out.println("║  🧼 Service SOAP (JAX-WS)                               ║");
        System.out.println("║     WSDL: " + SOAP_URL + "?wsdl           ║");
        System.out.println("║                                                          ║");
        System.out.println("║     Operations:                                          ║");
        System.out.println("║     • verifierEligibilite()                              ║");
        System.out.println("║     • calculerLimiteCredit()                             ║");
        System.out.println("║     • verifierStatutEligibilite()                        ║");
        System.out.println("║                                                          ║");
        System.out.println("║  💾 Base de données: H2 (In-Memory)                     ║");
        System.out.println("║     Tables: users, orders, payments, notifications       ║");
        System.out.println("║                                                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    /**
     * Arrête proprement les serveurs
     */
    private static void shutdown() {
        System.out.println("\n🛑 Arrêt de l'application...");

        try {
            // Arrêter le serveur REST
            if (restServer != null) {
                restServer.shutdownNow();
                System.out.println("✅ Serveur REST arrêté");
            }

            // Fermer la connexion à la base de données
            DatabaseConnection.close();
            System.out.println("✅ Base de données fermée");

            System.out.println("\n👋 Application arrêtée avec succès!");

        } catch (Exception e) {
            System.err.println("⚠️  Erreur lors de l'arrêt: " + e.getMessage());
        }
    }

    /**
     * Hook pour arrêter l'application proprement avec CTRL+C
     */
    static {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n\n⚠️  Signal d'arrêt reçu (CTRL+C)...");
            shutdown();
        }));
    }
}
