package org.example;

import java.sql.SQLException;

/**
 * An operation that can be executed and undone.
 */
public interface Command {

    /** Executes the operation. */
    void execute() throws SQLException;

    /** Reverses the operation. */
    void undo() throws SQLException;

    /** @return a short value for the action_log action_type column */
    String getActionType();

    /** @return an optional description for the action_log row */
    String getDescription();

    /** @return target_table value in action_log */
    String getTargetTable();

    /** @return target_id value in action_log */
    int getTargetId();

    /** @return profile field name, or null for non-profile actions */
    String getFieldName();

    /** @return value before the change */
    String getOldValue();

    /** @return value after the change */
    String getNewValue();
}
