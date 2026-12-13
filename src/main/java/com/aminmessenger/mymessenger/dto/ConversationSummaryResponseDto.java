package com.aminmessenger.mymessenger.dto;

import java.util.Date;

public record ConversationSummaryResponseDto(
        Long id,
        String contactFirstName,
        String contactEmail,
        String lastMessageContent,
        Date lastMessageCreatedAt,
        boolean lastMessageFromContact,
        long unreadCount) {}
