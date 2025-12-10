package com.bnpl.rest.resource;

import com.bnpl.dao.NotificationDAO;
import com.bnpl.metier.Notification;
import com.bnpl.rest.ModèlesREST.ApiResponse;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Path("/notifications")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class NotificationResource {
    private static final Logger logger = LoggerFactory.getLogger(NotificationResource.class);
    private final NotificationDAO notificationDAO = new NotificationDAO();

    /**
     * POST /api/notifications - Créer une notification
     */
    @POST
    public Response createNotification(Notification notification) {
        try {
            if (notification.getUserId() == null || notification.getType() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Données de notification invalides"))
                        .build();
            }

            Notification created = notificationDAO.create(notification);

            logger.info("Notification créée: {} pour utilisateur {}",
                    created.getId(), created.getUserId());

            return Response.status(Response.Status.CREATED)
                    .entity(ApiResponse.success("Notification créée", created))
                    .build();

        } catch (Exception e) {
            logger.error("Erreur lors de la création de la notification", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/notifications/{id} - Obtenir une notification
     */
    @GET
    @Path("/{id}")
    public Response getNotification(@PathParam("id") Long id) {
        try {
            Optional<Notification> notifOpt = notificationDAO.findById(id);

            if (notifOpt.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Notification non trouvée"))
                        .build();
            }

            return Response.ok(ApiResponse.success(notifOpt.get())).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de la notification", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/notifications/user/{userId} - Notifications d'un utilisateur
     */
    @GET
    @Path("/user/{userId}")
    public Response getUserNotifications(
            @PathParam("userId") Long userId,
            @QueryParam("unreadOnly") @DefaultValue("false") boolean unreadOnly) {
        try {
            List<Notification> notifications;

            if (unreadOnly) {
                notifications = notificationDAO.findUnreadByUserId(userId);
            } else {
                notifications = notificationDAO.findByUserId(userId);
            }

            return Response.ok(ApiResponse.success(notifications)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des notifications", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/notifications/user/{userId}/count - Nombre de notifications non lues
     */
    @GET
    @Path("/user/{userId}/count")
    public Response getUnreadCount(@PathParam("userId") Long userId) {
        try {
            int count = notificationDAO.countUnreadByUserId(userId);

            Map<String, Object> result = new HashMap<>();
            result.put("unreadCount", count);

            return Response.ok(ApiResponse.success(result)).build();

        } catch (Exception e) {
            logger.error("Erreur lors du comptage des notifications", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/notifications - Toutes les notifications
     */
    @GET
    public Response getAllNotifications() {
        try {
            List<Notification> notifications = notificationDAO.findAll();
            return Response.ok(ApiResponse.success(notifications)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des notifications", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * PUT /api/notifications/{id}/read - Marquer comme lue
     */
    @PUT
    @Path("/{id}/read")
    public Response markAsRead(@PathParam("id") Long id) {
        try {
            boolean updated = notificationDAO.markAsRead(id);

            if (!updated) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Notification non trouvée"))
                        .build();
            }

            logger.info("Notification {} marquée comme lue", id);

            return Response.ok(ApiResponse.success("Notification marquée comme lue", null)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour de la notification", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * PUT /api/notifications/user/{userId}/read-all - Marquer toutes comme lues
     */
    @PUT
    @Path("/user/{userId}/read-all")
    public Response markAllAsRead(@PathParam("userId") Long userId) {
        try {
            boolean updated = notificationDAO.markAllAsReadForUser(userId);

            String message = updated ?
                    "Toutes les notifications marquées comme lues" :
                    "Aucune notification à marquer";

            return Response.ok(ApiResponse.success(message, null)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la mise à jour des notifications", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * DELETE /api/notifications/{id} - Supprimer une notification
     */
    @DELETE
    @Path("/{id}")
    public Response deleteNotification(@PathParam("id") Long id) {
        try {
            boolean deleted = notificationDAO.delete(id);

            if (!deleted) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Notification non trouvée"))
                        .build();
            }

            return Response.ok(ApiResponse.success("Notification supprimée", null)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la suppression de la notification", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }
}
