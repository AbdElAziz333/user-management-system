package com.aziz.ums_backend.util.messages;

public enum ApiMessages {
    USER_NOT_FOUND("User not found"),
    EMAIL_IN_USE("Email already in use"),
    VERIFICATION_CODE_SENT("Verification code sent to your email"),
    BAD_OTP("OTP is wrong or expired, try to sign up again"),
    BAD_TOKEN("Token is wrong or expired, try to sign up again"),
    OTP_VERIFIED("OTP is verified and account created successfully"),
    INVALID_PASSWORD("Password is not correct");

    private String message;

    ApiMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return this.message;
    }

}
