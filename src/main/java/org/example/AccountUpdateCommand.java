package org.example;

import java.sql.SQLException;

/**
 * Updates one account field and restores it when undone.
 */
public class AccountUpdateCommand implements Command {

    private final User user;
    private final UserDAO userDAO;
    private final String field;
    private final String oldValue;
    private final String newValue;

    /**
     * Creates a reversible profile-field update.
     *
     * @param user     account owner
     * @param field    users-table profile field
     * @param oldValue hash or plain profile value as stored in the database
     * @param newValue hash or plain profile value to store
     */
    public AccountUpdateCommand(User user, String field,
                                String oldValue, String newValue) {
        this.user = user;
        this.userDAO = new UserDAO();
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    @Override
    public void execute() throws SQLException {
        userDAO.updateProfileField(user.getId(), field, newValue);
        updateInMemoryValue(newValue);
    }

    @Override
    public void undo() throws SQLException {
        userDAO.updateProfileField(user.getId(), field, oldValue);
        updateInMemoryValue(oldValue);
    }

    @Override
    public String getActionType() {
        return "ACCOUNT_UPDATE";
    }

    @Override
    public String getDescription() {
        return "Account field updated: " + field;
    }

    @Override
    public String getTargetTable() {
        return "users";
    }

    @Override
    public int getTargetId() {
        return user.getId();
    }

    @Override
    public String getFieldName() {
        return field;
    }

    @Override
    public String getOldValue() {
        return oldValue;
    }

    @Override
    public String getNewValue() {
        return newValue;
    }

    private void updateInMemoryValue(String value) {
        if (field.equals("name")) {
            user.setName(value);
        } else if (field.equals("surname")) {
            user.setSurname(value);
        }
    }
}
