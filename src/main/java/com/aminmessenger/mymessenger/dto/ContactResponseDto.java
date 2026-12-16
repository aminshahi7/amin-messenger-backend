package com.aminmessenger.mymessenger.dto;

public record ContactResponseDto(
    Long id,
    String firstName,
    String email,
    String profilePictureUrl
) {}
