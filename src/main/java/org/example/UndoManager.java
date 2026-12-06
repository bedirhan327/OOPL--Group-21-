package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Stack;

/**
 * Executes commands, keeps their undo stack and records actions in action_log.
 */
public class UndoManager {

    private final int userId;
    private final InputHelper input;
    private final Stack<UndoEntry> stack = new Stack<>();

    /**
     * Creates an undo history for a logged-in user.
     *
     * @param user  the user who owns this undo history
     * @param input shared console input helper
     */
    public UndoManager(User user, InputHelper input) {
        this.userId = user.getId();
        this.input = input;
    }

    /**
     * Executes a command and adds it to the user's in-memory undo stack.
     *
     * @param command command to execute
     * @throws SQLException when the command or action log operation fails
     */
    public void execute(Command command) throws SQLException {
        command.execute();

        try {
            int logId = insertActionLog(command);
            stack.push(new UndoEntry(command, logId));
        } catch (SQLException e) {
            try {
                command.undo();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        }
    }

    /**
     * Undoes the latest command owned by this user.
     *
     * Reverts the most recent command after confirmation.
     *
     * @throws SQLException when undo or action log update fails
     */
    public void undoLast() throws SQLException {
        if (stack.isEmpty()) {
            System.out.println("There is no action to undo.");
            return;
        }

        System.out.println("Last action: " + stack.peek().command.getDescription());

        if (!input.readYesNo("Do you want to undo it?")) {
            System.out.println("Undo cancelled.");
            return;
        }

        UndoEntry entry = stack.peek();
        entry.command.undo();
        try {
            markActionUndone(entry.logId);
        } catch (SQLException e) {
            try {
                entry.command.execute();
            } catch (SQLException restoreError) {
                e.addSuppressed(restoreError);
            }
            throw e;
        }
        stack.pop();
        System.out.println(ConsoleColors.GREEN + "Action undone."
                + ConsoleColors.RESET);
    }

    /**
     * Checks whether the current user has an undoable command.
     *
     * @return true when at least one command can be undone
     */
    public boolean canUndo() {
        return !stack.isEmpty();
    }

    private int insertActionLog(Command command) throws SQLException {
        String sql = "INSERT INTO action_log "
                + "(user_id, action_type, target_table, target_id, "
                + "field_name, old_value, new_value, is_undone) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, FALSE)";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setString(2, command.getActionType());
            stmt.setString(3, command.getTargetTable());
            stmt.setInt(4, command.getTargetId());
            stmt.setString(5, command.getFieldName());
            stmt.setString(6, command.getOldValue());
            stmt.setString(7, command.getNewValue());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Action log row could not be created.");
    }

    private void markActionUndone(int logId) throws SQLException {
        String sql = "UPDATE action_log SET is_undone = TRUE, "
                + "undone_at = NOW() "
                + "WHERE action_id = ? AND user_id = ?";

        try (Connection conn = DatabaseConnection.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, logId);
            stmt.setInt(2, userId);

            if (stmt.executeUpdate() != 1) {
                throw new SQLException(
                        "Only the action owner can undo this action.");
            }
        }
    }

    private static class UndoEntry {
        private final Command command;
        private final int logId;

        private UndoEntry(Command command, int logId) {
            this.command = command;
            this.logId = logId;
        }
    }
}
