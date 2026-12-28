package com.gagasinaja.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Program bimbingan aktif untuk Kelas Reguler / Batch dan Kelas One on One.
 * Memiliki relasi KOMPOSISI dengan MentorshipSession dan TimelineMilestone.
 */
// [PBO - ENKAPSULASI, COLLECTION & RELASI KOMPOSISI]: Mengelola sesi dan milestone milik 1 program pendampingan.
public class MentorshipProgram implements Serializable {

    private final String programId; // [PBO - FINAL & PRIVATE]: Identitas tetap & terenkapsulasi.
    private final String orderId;   // [PBO - RELASI ASOSIASI]: Terhubung ke transaksi Order.
    private final String studentId;
    private String studentName;
    private String mentorId;
    private String mentorName;
    private final String programType; // REGULER_BATCH atau ONE_ON_ONE
    private final int maxSessions;
    private String status; // AKTIF, SELESAI, DIBATALKAN
    // [PBO - RELASI KOMPOSISI & COLLECTION (List)]: Daftar sesi & milestone terikat mati ke MentorshipProgram ini.
    private final List<MentorshipSession> sessions;
    private final List<TimelineMilestone> milestones;

    public MentorshipProgram(String programId, String orderId, String studentId, String studentName,
                             String mentorId, String mentorName, String programType,
                             int maxSessions, String status) {
        this.programId = programId;
        this.orderId = orderId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.mentorId = mentorId;
        this.mentorName = mentorName;
        this.programType = programType;
        this.maxSessions = maxSessions;
        this.status = status;
        this.sessions = new ArrayList<>();
        this.milestones = new ArrayList<>();
    }

    public void addSession(MentorshipSession session) {
        if (session != null) {
            this.sessions.add(session);
        }
    }

    public void addMilestone(TimelineMilestone milestone) {
        if (milestone != null) {
            this.milestones.add(milestone);
        }
    }

    public int getCompletionPercentage() {
        if (milestones.isEmpty()) {
            return 0;
        }
        long done = milestones.stream().filter(TimelineMilestone::isCompleted).count();
        return (int) Math.round((done * 100.0) / milestones.size());
    }

    public long getActiveSessionCount() {
        return sessions.stream()
                .filter(s -> !"DIBATALKAN".equalsIgnoreCase(s.getStatus()))
                .count();
    }

    public String getProgramId() { return programId; }
    public String getOrderId() { return orderId; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getMentorId() { return mentorId; }
    public void setMentorId(String mentorId) { this.mentorId = mentorId; }
    public String getMentorName() { return mentorName; }
    public String getProgramType() { return programType; }
    public int getMaxSessions() { return maxSessions; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<MentorshipSession> getSessions() { return Collections.unmodifiableList(sessions); }
    public List<TimelineMilestone> getMilestones() { return Collections.unmodifiableList(milestones); }
}
