package com.aminmessenger.mymessenger.dto;

import java.util.Date;

public record ConversationSummaryResponseDto(
        Long id,
        String contactFirstName,
        String contactEmail,
        String contactProfilePictureUrl,
        String lastMessageContent,
        Date lastMessageCreatedAt,
        Date lastMessageReadAt,
        boolean lastMessageFromContact,
        long unreadCount,
        boolean contactOnline) {}
