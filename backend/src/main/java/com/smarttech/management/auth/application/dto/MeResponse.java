package com.smarttech.management.auth.application.dto;

import java.util.List;

public record MeResponse(
        String login,
        List<String> roles
) {
}