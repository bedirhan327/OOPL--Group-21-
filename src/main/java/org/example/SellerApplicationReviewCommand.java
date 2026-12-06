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
        updateApplication(approve ? "APPROVED" : "REJECTED", false);
        updateUser(approve ? "SELLER" : "CUSTOMER",
                approve ? "APPROVED" : "REJECTED");
    }

    @Override
    public void undo() throws SQLException {
        updateApplication("PENDING", true);
        updateUser("CUSTOMER", "PENDING");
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

    private void updateApplication(String status, boolean clearReview)
            throws SQLException {

        String sql = clearReview
                ? "UPDATE seller_applications "
                + "SET status = ?, reviewed_by = NULL, reviewed_at = NULL "
                + "WHERE application_id = ?"
                : "UPDATE seller_applications "
                + "SET status = ?, reviewed_by = ?, reviewed_at = NOW() "
                + "WHERE application_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, clearReview ? applicationId : adminId);

            if (!clearReview) {
                stmt.setInt(3, applicationId);
            }

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Seller application not found.");
            }
        }
    }

    private void updateUser(String role, String sellerStatus)
            throws SQLException {
        String sql = "UPDATE users SET role = ?, seller_status = ? "
                + "WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);
            stmt.setString(2, sellerStatus);
            stmt.setInt(3, applicantId);

            if (stmt.executeUpdate() != 1) {
                throw new SQLException("Applicant not found.");
            }
        }
    }
}
