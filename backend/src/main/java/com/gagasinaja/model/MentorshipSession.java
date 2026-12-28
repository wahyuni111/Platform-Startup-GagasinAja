package com.gagasinaja.model;

import java.io.Serializable;

/**
 * Sesi pertemuan mentoring @1 jam (Komposisi di dalam MentorshipProgram).
 */
// [PBO - ENKAPSULASI & RELASI KOMPOSISI (MentorshipProgram -> MentorshipSession)]:
// Data jadwal sesi disembunyikan lewat modifier 'private' dan selalu bergantung pada program induknya.
public class MentorshipSession implements Serializable {

    private final String sessionId;
    private final String programId; // [PBO - KOMPOSISI]: ID program pendampingan induk.
    private int sessionNumber;
    private String topic;
    private String scheduledAt;
    private int durationMinutes;
    private String meetingLink;
    private String status; // TERJADWAL, SELESAI, DIBATALKAN

    public MentorshipSession(String sessionId, String programId, int sessionNumber, String topic,
                             String scheduledAt, int durationMinutes, String meetingLink, String status) {
        this.sessionId = sessionId;
        this.programId = programId;
        this.sessionNumber = sessionNumber;
        this.topic = topic;
        this.scheduledAt = scheduledAt;
        this.durationMinutes = durationMinutes > 0 ? durationMinutes : 60;
        this.meetingLink = meetingLink;
        this.status = status;
    }

    public String getSessionId() { return sessionId; }
    public String getProgramId() { return programId; }
    public int getSessionNumber() { return sessionNumber; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(String scheduledAt) { this.scheduledAt = scheduledAt; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getMeetingLink() { return meetingLink; }
    public void setMeetingLink(String meetingLink) { this.meetingLink = meetingLink; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
