package com.gagasinaja.model;

import java.io.Serializable;

/**
 * Pesan di dalam Room Chat LMS Gagasin.Aja (terikat secara KOMPOSISI dengan ChatRoom).
 */
// [PBO - ENKAPSULASI & RELASI KOMPOSISI (ChatRoom -> ChatMessage)]:
// Field private terenkapsulasi; seluruh pesan bergantung pada room chat induknya.
public class ChatMessage implements Serializable {

    private final String messageId;
    private final String roomId; // [PBO - KOMPOSISI]: Menunjuk ke ChatRoom induk.
    private final String senderId;
    private final String senderName;
    private final String senderRole; // STUDENT, MENTOR, ADMIN
    private String content;
    private final String sentAt;

    public ChatMessage(String messageId, String roomId, String senderId,
                       String senderName, String senderRole, String content, String sentAt) {
        this.messageId = messageId;
        this.roomId = roomId;
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderRole = senderRole;
        this.content = content;
        this.sentAt = sentAt;
    }

    public String getMessageId() { return messageId; }
    public String getRoomId() { return roomId; }
    public String getSenderId() { return senderId; }
    public String getSenderName() { return senderName; }
    public String getSenderRole() { return senderRole; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getSentAt() { return sentAt; }
}
