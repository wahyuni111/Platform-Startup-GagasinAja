package com.gagasinaja.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Room Chat di dalam Gagasin LMS (pengganti WhatsApp Group).
 * - MENTOR_DIRECT  : Room chat privat antara Student/Tim dengan Mentor pendamping
 * - BATCH_CLASS    : Ruang diskusi kelas berkelompok (Kelas Reguler akses lifetime)
 * - PEJUANG_LOUNGE : Ruang komunitas pejuang esai terverifikasi
 *
 * Menerapkan:
 * - Relasi KOMPOSISI dengan ChatMessage (1 : 0..*)
 * - Relasi AGREGASI dengan User (anggota room tetap hidup bila room dihapus)
 */
// [PBO - ENKAPSULASI, COLLECTION, AGREGASI & KOMPOSISI]:
// Ruang chat internal LMS yang menggantikan WA Group.
public class ChatRoom implements Serializable {

    private final String roomId;
    private String roomName;
    private String roomType;         // MENTOR_DIRECT, BATCH_CLASS, PEJUANG_LOUNGE
    private String requiredPackage;  // REGULER_BATCH, ONE_ON_ONE, PROOFREADING, ANY_PAID
    private String studentId;        // [PBO - RELASI ASOSIASI]: Referensi ID Student.
    private String mentorId;         // [PBO - RELASI ASOSIASI]: Referensi ID Mentor.
    private String description;
    // [PBO - RELASI AGREGASI]: Jika ChatRoom dihapus, akun user anggota (memberIds) tetap ada di database.
    private final List<String> memberIds;     // Agregasi o-- User
    // [PBO - RELASI KOMPOSISI]: Jika ChatRoom dihapus, seluruh pesan di dalamnya ikut terhapus.
    private final List<ChatMessage> messages; // Komposisi *-- ChatMessage

    public ChatRoom(String roomId, String roomName, String roomType, String requiredPackage,
                    String studentId, String mentorId, String description) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.roomType = roomType;
        this.requiredPackage = requiredPackage;
        this.studentId = studentId;
        this.mentorId = mentorId;
        this.description = description;
        this.memberIds = new ArrayList<>();
        this.messages = new ArrayList<>();
    }

    // [PBO - SYNCHRONIZED]: Mengunci penulisan pesan agar rapi saat banyak user chat bersamaan.
    public synchronized void addMessage(ChatMessage msg) {
        if (msg != null) {
            this.messages.add(msg);
        }
    }

    public void addMemberId(String userId) {
        if (userId != null && !memberIds.contains(userId)) {
            memberIds.add(userId);
        }
    }

    public boolean canUserAccess(User user, List<String> activePackages) {
        if (user == null) return false;
        if ("ADMIN".equalsIgnoreCase(user.getRoleName())) return true;

        if ("MENTOR".equalsIgnoreCase(user.getRoleName())) {
            return mentorId == null || mentorId.equals(user.getUserId()) || !"MENTOR_DIRECT".equalsIgnoreCase(roomType);
        }

        // Student harus sudah memiliki minimal 1 paket terverifikasi Admin
        if (activePackages == null || activePackages.isEmpty()) {
            return false;
        }
        if ("MENTOR_DIRECT".equalsIgnoreCase(roomType)) {
            return user.getUserId().equals(studentId) || memberIds.contains(user.getUserId());
        }
        if ("ANY_PAID".equalsIgnoreCase(requiredPackage)) {
            return true;
        }
        return activePackages.contains(requiredPackage);
    }

    public String getRoomId() { return roomId; }
    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }
    public String getRoomType() { return roomType; }
    public String getRequiredPackage() { return requiredPackage; }
    public String getStudentId() { return studentId; }
    public String getMentorId() { return mentorId; }
    public String getDescription() { return description; }
    public List<String> getMemberIds() { return Collections.unmodifiableList(memberIds); }
    public List<ChatMessage> getMessages() { return Collections.unmodifiableList(messages); }
}
