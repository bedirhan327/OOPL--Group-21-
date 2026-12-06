package org.example;

import java.sql.SQLException;

/**
 * An operation that can be executed and undone.
 */
public interface Command {

    /**
     * Executes the operation.
     *
     * @throws SQLException when execution fails
     */
    void execute() throws SQLException;

    /**
     * Reverses the operation.
     *
     * @throws SQLException when undo fails
     */
    void undo() throws SQLException;

    /**
     * Gets the action type for the action log.
     *
     * @return a value accepted by action_log.action_type
     */
    String getActionType();

    /**
     * Gets a description of the command.
     *
     * @return a human-readable description
     */
    String getDescription();

    /**
     * Gets the target table for the action log.
     *
     * @return target_table value in action_log
     */
    String getTargetTable();

    /**
     * Gets the target row id for the action log.
     *
     * @return target_id value in action_log
     */
    int getTargetId();

    /**
     * Gets the affected field name.
     *
     * @return profile field name, or null for non-profile actions
     */
    String getFieldName();

    /**
     * Gets the value before the change.
     *
     * @return old value, or null
     */
    String getOldValue();

    /**
     * Gets the value after the change.
     *
     * @return new value, or null
     */
    String getNewValue();
}
