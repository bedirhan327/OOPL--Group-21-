package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Approves or rejects a pending seller application.
 */
public class SellerApplicationReviewCommand implements Command {

    private final int applicationId;
    private final int applicantId;
    private final int adminId;
    private final boolean approve;

    /**
     * Creates a reversible decision for one pending application.
     *
     * @param applicationId application being reviewed
     * @param applicantId applicant user id
     * @param adminId acting administrator id
     * @param approve true to approve, false to reject
     */
    public SellerApplicationReviewCommand(int applicationId,
                                          int applicantId,
                                          int adminId,
                                          boolean approve) {
        this.applicationId = applicationId;
        this.applicantId = applicantId;
        this.adminId = adminId;
        this.approve = approve;
    }

    @Override
    public void execute() throws SQLException {
        String decision = approve ? "APPROVED" : "REJECTED";
        String role = approve ? "SELLER" : "CUSTOMER";

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try {
                updateApplication(conn, decision, "PENDING", false);
                updateUser(conn, role, decision, "CUSTOMER", "PENDING");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void undo() throws SQLException {
        String currentStatus = approve ? "APPROVED" : "REJECTED";
        String currentRole = approve ? "SELLER" : "CUSTOMER";

        try (Connection conn = DatabaseConnection.connect()) {
            conn.setAutoCommit(false);
            try {
                updateApplication(conn, "PENDING", currentStatus, true);
                updateUser(conn, "CUSTOMER", "PENDING",
                        currentRole, currentStatus);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public String getActionType() {
        return approve ? "SELLER_APPROVE" : "SELLER_REJECT";
    }

    @Override
    public String getDescription() {
        return "Seller application " + applicationId
                + (approve ? " approved." : " rejected.");
    }

    @Override
    public String getTargetTable() {
        return "seller_applications";
    }

    @Override
    public int getTargetId() {
        return applicationId;
    }

    @Override
    public String getFieldName() {
        return "status";
    }

    @Override
    public String getOldValue() {
        return "PENDING";
    }

    @Override
    public String getNewValue() {
        return approve ? "APPROVED" : "REJECTED";
    }

    private void updateApplication(Connection conn, String status,
                                   String expectedStatus, boolean clearReview)
            throws SQLException {

        String sql = clearReview
                ? "UPDATE seller_applications "
                + "SET status = ?, reviewed_by = NULL, reviewed_at = NULL "
                + "WHERE application_id = ? AND status = ?"
                : "UPDATE seller_applications "
                + "SET status = ?, reviewed_by = ?, reviewed_at = NOW() "
                + "WHERE application_id = ? AND status = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            if (clearReview) {
                stmt.setInt(2, applicationId);
                stmt.setString(3, expectedStatus);
            } else {
                stmt.setInt(2, adminId);
                stmt.setInt(3, applicationId);
                stmt.setString(4, expectedStatus);
            }

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Seller application not found.");
            }
        }
    }

    private void updateUser(Connection conn, String role, String sellerStatus,
                            String expectedRole, String expectedStatus)
            throws SQLException {
        String sql = "UPDATE users SET role = ?, seller_status = ? "
                + "WHERE user_id = ? AND role = ? AND seller_status = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            stmt.setString(2, sellerStatus);
            stmt.setInt(3, applicantId);
            stmt.setString(4, expectedRole);
            stmt.setString(5, expectedStatus);

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Applicant not found.");
            }
        }
    }
}
