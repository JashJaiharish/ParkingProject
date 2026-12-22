package com.parking.repository;

import com.parking.model.PasswordResetAudit;
import com.parking.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PasswordResetAuditRepository {
    private final DatabaseConnection dbConnection;

    public PasswordResetAuditRepository() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Inserts an audit record and returns generated id or -1
     */
    public int insert(PasswordResetAudit audit) throws SQLException {
        String sql = "INSERT INTO password_reset_audit (user_id, admin_user_id, note) VALUES (?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, audit.getUserId());
            if (audit.getAdminUserId() == null) {
                stmt.setNull(2, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(2, audit.getAdminUserId());
            }
            stmt.setString(3, audit.getNote());

            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return -1;
    }
}
