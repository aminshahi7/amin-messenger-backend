package com.aminmessenger.mymessenger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatMessageRequestDto(
        @NotBlank @Size(max = 10000) String content) {}
