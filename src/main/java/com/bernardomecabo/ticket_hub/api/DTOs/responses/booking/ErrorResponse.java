package com.bernardomecabo.ticket_hub.api.DTOs.responses.booking;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ErrorResponse {
    private String message;
    private List<String> details;

    public List<String> getDetails() {
        if (details == null) {
            details = new ArrayList<>();
        }
        return details;
    }
}
