package com.aminmessenger.mymessenger.dto;

import java.util.Date;

public record ChatMessageResponseDto(
        Long id,
        String content,
        Date createdAt,
        Long senderId,
        String senderEmail,
        String senderFirstName,
        String senderProfilePictureUrl,
        Date readAt) {}
