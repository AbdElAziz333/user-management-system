package com.aziz.ums_backend.util.messages;

public enum ApiMessages {
    USER_NOT_FOUND("User not found"),
    EMAIL_IN_USE("Email already in use"),
    VERIFICATION_CODE_SENT("Verification code sent to your email"),
    OTP_VERIFIED("OTP is verified and account created successfully"),
    INVALID_PASSWORD("Password is not correct"),
    INVALID_CREDENTIALS("Email or password is wrong"),
    INVALID_OTP("OTP is wrong or expired, try to sign up again"),
    INVALID_TOKEN("Token is wrong or expired, try to sign up again"),
    UNAUTHORIZED_ERROR("User is not authorized, please try to login first");

    private String message;

    ApiMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return this.message;
    }

}
