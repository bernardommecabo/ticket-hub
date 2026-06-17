package com.bernardomecabo.ticket_hub.api.DTOs.responses;

import java.util.ArrayList;
import java.util.List;


public class ErrorResponse {
    private String message;
    private List<String> details;

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getDetails() {
        if (details == null) {
            details = new ArrayList<>();
        }
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}
