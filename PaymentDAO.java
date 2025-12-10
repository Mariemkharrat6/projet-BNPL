package com.bnpl.dao;

import com.bnpl.metier.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentDAO {
    private static final Logger logger = LoggerFactory.getLogger(PaymentDAO.class);

    public Payment create(Payment payment) throws SQLException {
        String sql = """
            INSERT INTO payments (user_id, order_id, amount, status,payment_method, due_date, transaction_id)
            VALUES (?, ?, ?, ?, ?, ?, ?) """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setLong(1, payment.getUserId());
            pstmt.setObject(2, payment.getOrderId());
            pstmt.setDouble(3, payment.getAmount());
            pstmt.setString(4, payment.getStatus().name());
            pstmt.setString(5, payment.getPaymentMethod().name());
            pstmt.setTimestamp(6, payment.getDueDate() != null ?
                    Timestamp.valueOf(payment.getDueDate()) : null);
            pstmt.setString(7, payment.getTransactionId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Échec de la création du paiement");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    payment.setId(generatedKeys.getLong(1));
                    logger.info("Paiement créé avec succès: {}", payment.getId());
                    return payment;
                } else {
                    throw new SQLException("Échec de la création du paiement, pas d'ID obtenu");
                }
            }
        }
    }

    public Optional<Payment> findById(Long id) throws SQLException {
        String sql = "SELECT * FROM payments WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToPayment(rs));
                }
            }
        }

        return Optional.empty();
    }

    public List<Payment> findByUserId(Long userId) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE user_id = ? ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }

        return payments;
    }

    public List<Payment> findByOrderId(Long orderId) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE order_id = ? ORDER BY due_date";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, orderId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }

        return payments;
    }

    public List<Payment> findByStatus(Payment.PaymentStatus status) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE status = ? ORDER BY due_date";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.name());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapResultSetToPayment(rs));
                }
            }
        }

        return payments;
    }

    public List<Payment> findAll() throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments ORDER BY created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                payments.add(mapResultSetToPayment(rs));
            }
        }

        return payments;
    }

    public Payment update(Payment payment) throws SQLException {
        String sql = """
            UPDATE payments
            SET status = ?, paid_date = ?, transaction_id = ?
            WHERE id = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, payment.getStatus().name());
            pstmt.setTimestamp(2, payment.getPaidDate() != null ?
                    Timestamp.valueOf(payment.getPaidDate()) : null);
            pstmt.setString(3, payment.getTransactionId());
            pstmt.setLong(4, payment.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Échec de la mise à jour du paiement");
            }

            logger.info("Paiement mis à jour: {}", payment.getId());
            return payment;
        }
    }

    public boolean delete(Long id) throws SQLException {
        String sql = "DELETE FROM payments WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Paiement supprimé: {}", id);
                return true;
            }

            return false;
        }
    }

    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setId(rs.getLong("id"));
        payment.setUserId(rs.getLong("user_id"));

        Long orderId = rs.getObject("order_id", Long.class);
        payment.setOrderId(orderId);

        payment.setAmount(rs.getDouble("amount"));
        payment.setStatus(Payment.PaymentStatus.valueOf(rs.getString("status")));
        payment.setPaymentMethod(Payment.PaymentMethod.valueOf(rs.getString("payment_method")));

        Timestamp dueDate = rs.getTimestamp("due_date");
        if (dueDate != null) {
            payment.setDueDate(dueDate.toLocalDateTime());
        }

        Timestamp paidDate = rs.getTimestamp("paid_date");
        if (paidDate != null) {
            payment.setPaidDate(paidDate.toLocalDateTime());
        }

        payment.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        payment.setTransactionId(rs.getString("transaction_id"));

        return payment;
    }
}
