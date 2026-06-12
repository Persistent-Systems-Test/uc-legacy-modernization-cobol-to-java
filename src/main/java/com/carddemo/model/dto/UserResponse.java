package com.carddemo.model.dto;

public record UserResponse(
        String userId,
        String firstName,
        String lastName,
        String userType
) {
}
