package com.bnpl.rest.resource;

import com.bnpl.dao.NotificationDAO;
import com.bnpl.dao.PaymentDAO;
import com.bnpl.dao.UserDAO;
import com.bnpl.metier.Notification;
import com.bnpl.metier.Payment;
import com.bnpl.metier.User;
import com.bnpl.rest.ModèlesREST.ApiResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentResource {
    private static final Logger logger = LoggerFactory.getLogger(PaymentResource.class);
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    /**
     * POST /api/payments - Créer un nouveau paiement
     */
    @POST
    public Response createPayment(Payment payment) {
        try {
            // Validation
            if (payment.getUserId() == null || payment.getAmount() <= 0) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Données de paiement invalides"))
                        .build();
            }

            // Vérifier que l'utilisateur existe
            Optional<User> userOpt = userDAO.findById(payment.getUserId());
            if (userOpt.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Utilisateur non trouvé"))
                        .build();
            }

            User user = userOpt.get();

            // Vérifier si l'utilisateur peut emprunter ce montant
            if (payment.getPaymentMethod() == Payment.PaymentMethod.BNPL) {
                if (!user.canBorrow(payment.getAmount())) {
                    return Response.status(Response.Status.BAD_REQUEST)
                            .entity(ApiResponse.error("Crédit insuffisant ou non éligible"))
                            .build();
                }

                // Mettre à jour le crédit utilisé
                user.updateCreditUsage(payment.getAmount());
                userDAO.update(user);
            }

            // Créer le paiement
            Payment createdPayment = paymentDAO.create(payment);

            // Créer une notification
            if (payment.getDueDate() != null) {
                Notification notif = Notification.createPaymentDueNotification(
                        user.getId(),
                        payment.getAmount(),
                        payment.getDueDate()
                );
                notificationDAO.create(notif);
            }

            logger.info("Paiement créé: {} pour utilisateur {}", createdPayment.getId(), user.getId());

            return Response.status(Response.Status.CREATED)
                    .entity(ApiResponse.success("Paiement créé avec succès", createdPayment))
                    .build();

        } catch (Exception e) {
            logger.error("Erreur lors de la création du paiement", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/payments/{id} - Obtenir un paiement
     */
    @GET
    @Path("/{id}")
    public Response getPayment(@PathParam("id") Long id) {
        try {
            Optional<Payment> paymentOpt = paymentDAO.findById(id);

            if (paymentOpt.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Paiement non trouvé"))
                        .build();
            }

            return Response.ok(ApiResponse.success(paymentOpt.get())).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du paiement", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/payments/user/{userId} - Paiements d'un utilisateur
     */
    @GET
    @Path("/user/{userId}")
    public Response getUserPayments(@PathParam("userId") Long userId) {
        try {
            List<Payment> payments = paymentDAO.findByUserId(userId);
            return Response.ok(ApiResponse.success(payments)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des paiements", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/payments - Tous les paiements
     */
    @GET
    public Response getAllPayments() {
        try {
            List<Payment> payments = paymentDAO.findAll();
            return Response.ok(ApiResponse.success(payments)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des paiements", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * PUT /api/payments/{id}/complete - Marquer un paiement comme complété
     */
    @PUT
    @Path("/{id}/complete")
    public Response completePayment(@PathParam("id") Long id) {
        try {
            Optional<Payment> paymentOpt = paymentDAO.findById(id);

            if (paymentOpt.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Paiement non trouvé"))
                        .build();
            }

            Payment payment = paymentOpt.get();

            if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Paiement déjà complété"))
                        .build();
            }

            // Marquer comme complété
            String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8);
            payment.markAsCompleted(transactionId);
            paymentDAO.update(payment);

            // Si c'était un paiement BNPL, libérer le crédit
            if (payment.getPaymentMethod() == Payment.PaymentMethod.BNPL) {
                Optional<User> userOpt = userDAO.findById(payment.getUserId());
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    user.releaseCreditUsage(payment.getAmount());
                    userDAO.update(user);
                }
            }

            // Créer une notification
            Notification notif = Notification.createPaymentCompletedNotification(
                    payment.getUserId(),
                    payment.getAmount()
            );
            notificationDAO.create(notif);

            logger.info("Paiement {} marqué comme complété", id);

            return Response.ok(ApiResponse.success("Paiement traité avec succès", payment)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la complétion du paiement", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * DELETE /api/payments/{id} - Supprimer un paiement
     */
    @DELETE
    @Path("/{id}")
    public Response deletePayment(@PathParam("id") Long id) {
        try {
            boolean deleted = paymentDAO.delete(id);

            if (!deleted) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Paiement non trouvé"))
                        .build();
            }

            return Response.ok(ApiResponse.success("Paiement supprimé", null)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la suppression du paiement", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }
}
