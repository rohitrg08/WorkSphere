package com.worksphere.dto.response;

/**
 * Simple message wrapper for non-entity endpoints (e.g. registration, logout, delete confirmations).
 */
public class ApiMessageResponse {

    private String message;

    public ApiMessageResponse() {
    }

    public ApiMessageResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
