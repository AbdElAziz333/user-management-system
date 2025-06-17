package com.aziz.ums_backend.util;

public enum ResponseKey {
    EMAIL_IN_USE("Email is already in use."),
    USER_REGISTERED("User registered successfully."),
    USER_UPDATED("User updated successfully."),
    USER_DELETED("User deleted successfully."),
    USER_NOT_FOUND("User not found."),
    INVALID_INPUT("Invalid input provided."),
    SOMETHING_WENT_WRONG("Something went wrong. Please try again later."),
    CANNOT_UPDATE_ID("User ID cannot be updated."),
    OLD_PASSWORD_INVALID("Old password is invalid."),
    PASSWORD_UPDATED("Password updated successfully.");

    private final String message;

    ResponseKey(String message) {
        this.message = message;
    }

    public String getMessage() {
        return this.message;
    }
}