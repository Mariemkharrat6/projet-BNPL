package com.bnpl.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestion de la connexion à la base de données H2
 * Utilise HikariCP pour le pool de connexions
 * Architecture REST pure - Conforme TP3
 */
public class DatabaseConnection {
    private static HikariDataSource dataSource;

    static {
        try {
            initializeDatabase();
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation de la base de données: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Impossible d'initialiser la base de données", e);
        }
    }

    /**
     * Initialise le pool de connexions HikariCP et crée les tables
     */
    private static void initializeDatabase() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:h2:mem:bnpldb;DB_CLOSE_DELAY=-1;MODE=MySQL");
        config.setUsername("sa");
        config.setPassword("");
        config.setDriverClassName("org.h2.Driver");

        // Configuration du pool
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setPoolName("BNPL-HikariPool");

        dataSource = new HikariDataSource(config);

        createTables();
        System.out.println("✅ Base de données H2 initialisée avec succès");
    }

    /**
     * Crée toutes les tables de la base de données
     */
    private static void createTables() {
        // Table users
        String createUsersTable =
                "CREATE TABLE IF NOT EXISTS users (" +
                        "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                        "  email VARCHAR(255) UNIQUE NOT NULL," +
                        "  password_hash VARCHAR(255) NOT NULL," +
                        "  full_name VARCHAR(255) NOT NULL," +
                        "  phone_number VARCHAR(20)," +
                        "  credit_limit DOUBLE DEFAULT 0.0," +
                        "  used_credit DOUBLE DEFAULT 0.0," +
                        "  status VARCHAR(20) DEFAULT 'ACTIVE'," +
                        "  eligible BOOLEAN DEFAULT FALSE," +
                        "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ")";

        // Table orders
        String createOrdersTable =
                "CREATE TABLE IF NOT EXISTS orders (" +
                        "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                        "  user_id BIGINT NOT NULL," +
                        "  total_amount DOUBLE NOT NULL," +
                        "  status VARCHAR(20) DEFAULT 'PENDING'," +
                        "  installments INT DEFAULT 3," +
                        "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "  completed_at TIMESTAMP," +
                        "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                        ")";

        // Table payments
        String createPaymentsTable =
                "CREATE TABLE IF NOT EXISTS payments (" +
                        "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                        "  user_id BIGINT NOT NULL," +
                        "  order_id BIGINT," +
                        "  amount DOUBLE NOT NULL," +
                        "  status VARCHAR(20) DEFAULT 'PENDING'," +
                        "  payment_method VARCHAR(20) NOT NULL," +
                        "  due_date TIMESTAMP," +
                        "  paid_date TIMESTAMP," +
                        "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "  transaction_id VARCHAR(100)," +
                        "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                        "  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL" +
                        ")";

        // Table notifications
        String createNotificationsTable =
                "CREATE TABLE IF NOT EXISTS notifications (" +
                        "  id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                        "  user_id BIGINT NOT NULL," +
                        "  type VARCHAR(50) NOT NULL," +
                        "  title VARCHAR(255) NOT NULL," +
                        "  message TEXT NOT NULL," +
                        "  is_read BOOLEAN DEFAULT FALSE," +
                        "  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                        "  read_at TIMESTAMP," +
                        "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                        ")";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createUsersTable);
            stmt.execute(createOrdersTable);
            stmt.execute(createPaymentsTable);
            stmt.execute(createNotificationsTable);

            System.out.println("✅ Tables créées avec succès");

        } catch (SQLException e) {
            System.err.println("Erreur lors de la création des tables: " + e.getMessage());
            throw new RuntimeException("Impossible de créer les tables", e);
        }
    }

    /**
     * Obtient une connexion depuis le pool HikariCP
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("Le pool de connexions n'est pas initialisé");
        }
        return dataSource.getConnection();
    }

    /**
     * Ferme le pool de connexions
     */
    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("✅ Pool de connexions fermé");
        }
    }

    /**
     * Réinitialise la base de données (pour tests)
     */
    public static void resetDatabase() {
        System.out.println("⚠️  Réinitialisation de la base de données...");

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("DROP TABLE IF EXISTS notifications");
            stmt.execute("DROP TABLE IF EXISTS payments");
            stmt.execute("DROP TABLE IF EXISTS orders");
            stmt.execute("DROP TABLE IF EXISTS users");

            createTables();
            System.out.println("✅ Base de données réinitialisée");

        } catch (SQLException e) {
            System.err.println("Erreur lors de la réinitialisation: " + e.getMessage());
        }
    }

    /**
     * Vérifie la santé de la connexion
     */
    public static boolean isHealthy() {
        try (Connection conn = getConnection()) {
            return conn.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Obtient les statistiques du pool
     */
    public static String getPoolStats() {
        if (dataSource == null) {
            return "Pool non initialisé";
        }

        return String.format(
                "Pool: Total=%d, Active=%d, Idle=%d, Waiting=%d",
                dataSource.getHikariPoolMXBean().getTotalConnections(),
                dataSource.getHikariPoolMXBean().getActiveConnections(),
                dataSource.getHikariPoolMXBean().getIdleConnections(),
                dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection()
        );
    }
}
