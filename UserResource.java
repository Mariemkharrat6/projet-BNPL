package com.bnpl.rest.resource;

import com.bnpl.dao.NotificationDAO;
import com.bnpl.dao.UserDAO;
import com.bnpl.metier.Notification;
import com.bnpl.metier.User;
import com.bnpl.rest.ModèlesREST.ApiResponse;
import com.bnpl.rest.ModèlesREST.LoginRequest;
import com.bnpl.security.JwtTokenProvider;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {
    private static final Logger logger = LoggerFactory.getLogger(UserResource.class);
    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    /**
     * POST /api/users/register - Inscription
     */
    @POST
    @Path("/register")
    public Response register(User user) {
        try {
            // Validation
            if (user.getEmail() == null || user.getPasswordHash() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error("Email et mot de passe requis"))
                        .build();
            }

            // Vérifier si l'email existe déjà
            Optional<User> existing = userDAO.findByEmail(user.getEmail());
            if (existing.isPresent()) {
                return Response.status(Response.Status.CONFLICT)
                        .entity(ApiResponse.error("Cet email est déjà utilisé"))
                        .build();
            }

            // Hasher le mot de passe
            String hashedPassword = BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt());
            user.setPasswordHash(hashedPassword);

            // Créer l'utilisateur
            User createdUser = userDAO.create(user);

            // Créer une notification de bienvenue
            Notification welcomeNotif = Notification.createWelcomeNotification(
                    createdUser.getId(),
                    createdUser.getFullName()
            );
            notificationDAO.create(welcomeNotif);

            logger.info("Nouvel utilisateur enregistré: {}", createdUser.getEmail());

            // Ne pas retourner le password hash
            createdUser.setPasswordHash(null);

            return Response.status(Response.Status.CREATED)
                    .entity(ApiResponse.success("Utilisateur créé avec succès", createdUser))
                    .build();

        } catch (Exception e) {
            logger.error("Erreur lors de l'inscription", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur lors de l'inscription: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * POST /api/users/login - Connexion
     */
    @POST
    @Path("/login")
    public Response login(LoginRequest request) {
        try {
            Optional<User> userOpt = userDAO.findByEmail(request.getEmail());

            if (userOpt.isEmpty()) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(ApiResponse.error("Email ou mot de passe incorrect"))
                        .build();
            }

            User user = userOpt.get();

            // Vérifier le mot de passe
            if (!BCrypt.checkpw(request.getPassword(), user.getPasswordHash())) {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(ApiResponse.error("Email ou mot de passe incorrect"))
                        .build();
            }

            // Générer le token JWT
            String token = JwtTokenProvider.generateToken(user.getId(), user.getEmail());

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("userId", user.getId());
            response.put("email", user.getEmail());
            response.put("fullName", user.getFullName());

            logger.info("Utilisateur connecté: {}", user.getEmail());

            return Response.ok(ApiResponse.success("Connexion réussie", response)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la connexion", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur lors de la connexion: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/users/{id} - Obtenir un utilisateur
     */
    @GET
    @Path("/{id}")
    public Response getUser(@PathParam("id") Long id) {
        try {
            Optional<User> userOpt = userDAO.findById(id);

            if (userOpt.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Utilisateur non trouvé"))
                        .build();
            }

            User user = userOpt.get();
            user.setPasswordHash(null); // Ne pas exposer le hash

            return Response.ok(ApiResponse.success(user)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération de l'utilisateur", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/users/{id}/credit - Informations crédit
     */
    @GET
    @Path("/{id}/credit")
    public Response getCreditInfo(@PathParam("id") Long id) {
        try {
            Optional<User> userOpt = userDAO.findById(id);

            if (userOpt.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error("Utilisateur non trouvé"))
                        .build();
            }

            User user = userOpt.get();

            Map<String, Object> creditInfo = new HashMap<>();
            creditInfo.put("creditLimit", user.getCreditLimit());
            creditInfo.put("usedCredit", user.getUsedCredit());
            creditInfo.put("availableCredit", user.getAvailableCredit());
            creditInfo.put("eligible", user.isEligible());

            return Response.ok(ApiResponse.success(creditInfo)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des infos crédit", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }

    /**
     * GET /api/users - Liste de tous les utilisateurs (admin)
     */
    @GET
    public Response getAllUsers() {
        try {
            var users = userDAO.findAll();
            users.forEach(u -> u.setPasswordHash(null));

            return Response.ok(ApiResponse.success(users)).build();

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des utilisateurs", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error("Erreur serveur: " + e.getMessage()))
                    .build();
        }
    }
}
