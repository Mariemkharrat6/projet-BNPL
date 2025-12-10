package com.bnpl.soap.service;

import com.bnpl.dao.NotificationDAO;
import com.bnpl.dao.UserDAO;
import com.bnpl.metier.Notification;
import com.bnpl.metier.User;
import com.bnpl.security.JwtTokenProvider;
import jakarta.jws.WebService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@WebService(
        endpointInterface = "com.bnpl.soap.service.IEligibiliteService",
        serviceName = "EligibiliteService",
        portName = "EligibilitePort",
        targetNamespace = "http://soap.bnpl.com/"
)
public class EligibiliteServiceImpl implements IEligibiliteService {
    private static final Logger logger = LoggerFactory.getLogger(EligibiliteServiceImpl.class);
    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    /**
     * Critères d'éligibilité BNPL:
     * - Email valide
     * - Téléphone valide
     * - Montant demandé > 0
     * - Calcul automatique de la limite selon un algorithme
     */
    @Override
    public EligibiliteResponse verifierEligibilite(
            Long userId,
            String email,
            String fullName,
            String phoneNumber,
            double requestedAmount,
            String authToken) {

        try {
            logger.info("Vérification éligibilité pour userId: {}, email: {}", userId, email);

            // 1. Validation du token
            if (authToken == null || !JwtTokenProvider.validateToken(authToken)) {
                logger.warn("Token JWT invalide");
                return EligibiliteResponse.error("Token d'authentification invalide");
            }

            // 2. Validation des paramètres
            if (userId == null || email == null || email.isEmpty()) {
                return EligibiliteResponse.error("Paramètres invalides");
            }

            if (requestedAmount <= 0) {
                return EligibiliteResponse.rejected(userId, "Montant demandé invalide");
            }

            // 3. Récupérer l'utilisateur
            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return EligibiliteResponse.error("Utilisateur non trouvé");
            }

            User user = userOpt.get();

            // 4. Vérifier si déjà éligible
            if (user.isEligible() && user.getCreditLimit() >= requestedAmount) {
                logger.info("Utilisateur {} déjà éligible avec limite: {}", userId, user.getCreditLimit());
                return EligibiliteResponse.approved(userId, user.getCreditLimit());
            }

            // 5. Calcul de la limite de crédit (algorithme simple)
            double calculatedLimit = calculerLimiteCredit(userId, authToken);

            // 6. Vérifier si le montant demandé est dans la limite
            if (requestedAmount > calculatedLimit) {
                return EligibiliteResponse.rejected(
                        userId,
                        "Montant demandé (" + requestedAmount + "€) supérieur à la limite calculée (" + calculatedLimit + "€)"
                );
            }

            // 7. Approuver l'éligibilité
            boolean updated = userDAO.updateEligibility(userId, true, calculatedLimit);

            if (!updated) {
                return EligibiliteResponse.error("Erreur lors de la mise à jour de l'éligibilité");
            }

            // 8. Créer une notification
            Notification notif = Notification.createEligibilityApprovedNotification(userId, calculatedLimit);
            notificationDAO.create(notif);

            logger.info("Éligibilité approuvée pour userId: {} avec limite: {}", userId, calculatedLimit);

            return EligibiliteResponse.approved(userId, calculatedLimit);

        } catch (Exception e) {
            logger.error("Erreur lors de la vérification d'éligibilité", e);
            return EligibiliteResponse.error("Erreur serveur: " + e.getMessage());
        }
    }

    /**
     * Calcule la limite de crédit basée sur un algorithme simplifié
     * Dans un vrai système: score de crédit, historique, revenus, etc.
     */
    @Override
    public double calculerLimiteCredit(Long userId, String authToken) {
        try {
            // Validation du token
            if (authToken == null || !JwtTokenProvider.validateToken(authToken)) {
                logger.warn("Token JWT invalide lors du calcul de limite");
                return 0.0;
            }

            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return 0.0;
            }

            User user = userOpt.get();

            // Algorithme simplifié de calcul de limite
            // Dans la réalité: API de score de crédit, analyse bancaire, etc.

            double baseLimit = 500.0; // Limite de base

            // Bonus pour email vérifié (simulé)
            if (user.getEmail() != null && user.getEmail().contains("@")) {
                baseLimit += 200.0;
            }

            // Bonus pour téléphone (simulé)
            if (user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()) {
                baseLimit += 200.0;
            }

            // Bonus pour nom complet (simulé)
            if (user.getFullName() != null && user.getFullName().length() > 5) {
                baseLimit += 100.0;
            }

            // Limite maximale
            double maxLimit = 2000.0;
            double calculatedLimit = Math.min(baseLimit, maxLimit);

            logger.info("Limite calculée pour userId {}: {}", userId, calculatedLimit);

            return calculatedLimit;

        } catch (Exception e) {
            logger.error("Erreur lors du calcul de la limite de crédit", e);
            return 0.0;
        }
    }

    /**
     * Vérifie le statut d'éligibilité actuel d'un utilisateur
     */
    @Override
    public EligibiliteResponse verifierStatutEligibilite(Long userId, String authToken) {
        try {
            logger.info("Vérification du statut d'éligibilité pour userId: {}", userId);

            // Validation du token
            if (authToken == null || !JwtTokenProvider.validateToken(authToken)) {
                return EligibiliteResponse.error("Token d'authentification invalide");
            }

            // Récupérer l'utilisateur
            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return EligibiliteResponse.error("Utilisateur non trouvé");
            }

            User user = userOpt.get();

            // Retourner le statut actuel
            if (user.isEligible()) {
                return EligibiliteResponse.approved(userId, user.getCreditLimit());
            } else {
                return EligibiliteResponse.rejected(userId, "Non éligible");
            }

        } catch (Exception e) {
            logger.error("Erreur lors de la vérification du statut", e);
            return EligibiliteResponse.error("Erreur serveur: " + e.getMessage());
        }
    }
}
