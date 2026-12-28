package com.gagasinaja.service;

import com.gagasinaja.dao.MentorshipDAO;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.QuotaExceededException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.MentorshipProgram;
import com.gagasinaja.model.MentorshipSession;
import com.gagasinaja.model.TimelineMilestone;
import com.gagasinaja.util.ValidationUtil;
import java.time.LocalDate;
import java.util.List;

/**
 * Service manajemen program mentoring, penjadwalan 3x sesi @1 jam (synchronized),
 * dan penyusunan timeline pengerjaan hingga submission.
 */
// [PBO - SYNCHRONIZED, EXCEPTION & CRUD]: Mengunci penjadwalan 3 sesi agar tidak melebihi kuota (QuotaExceededException).
public class MentorshipService {

    private final MentorshipDAO mentorshipDAO = new MentorshipDAO();

    public List<MentorshipProgram> getProgramsForStudent(String studentId) throws DatabaseException {
        return mentorshipDAO.findByStudentId(studentId);
    }

    public List<MentorshipProgram> getProgramsForMentor(String mentorId) throws DatabaseException {
        return mentorshipDAO.findByMentorId(mentorId);
    }

    public List<MentorshipProgram> getAllPrograms() throws DatabaseException {
        return mentorshipDAO.findAll();
    }

    /**
     * Synchronized method untuk mencegah dua permintaan menjadwalkan sesi melebihi kuota (3x pertemuan).
     */
    // [PBO - SYNCHRONIZED & CUSTOM EXCEPTION]: Jika sesi sudah 3x, lempar QuotaExceededException.
    public synchronized void scheduleSession(String programId, String topic, String scheduledAt, String meetingLink)
            throws ValidationException, QuotaExceededException, DatabaseException {
        MentorshipProgram prog = mentorshipDAO.findById(programId);
        if (prog == null) {
            throw new ValidationException("Program mentoring tidak ditemukan.");
        }
        long activeCount = prog.getActiveSessionCount();
        if (activeCount >= prog.getMaxSessions()) {
            throw new QuotaExceededException("Kuota maksimal " + prog.getMaxSessions() + " sesi pertemuan sudah tercapai.");
        }

        int nextNumber = prog.getSessions().size() + 1;
        MentorshipSession session = new MentorshipSession(
                ValidationUtil.generateId("SES"),
                programId,
                nextNumber,
                ValidationUtil.requireNonBlank(topic, "Topik pertemuan"),
                ValidationUtil.requireNonBlank(scheduledAt, "Jadwal waktu"),
                60,
                ValidationUtil.requireNonBlank(meetingLink, "Tautan meeting (Zoom/GMeet)"),
                "TERJADWAL"
        );
        mentorshipDAO.insertSession(session);
    }

    public void updateSessionStatus(String sessionId, String status) throws ValidationException, DatabaseException {
        String clean = ValidationUtil.requireNonBlank(status, "Status sesi").toUpperCase();
        mentorshipDAO.updateSessionStatus(sessionId, clean);
    }

    public void deleteSession(String sessionId) throws DatabaseException {
        mentorshipDAO.deleteSessionById(sessionId);
    }

    public void addMilestone(String programId, String stepName, String targetDateRaw)
            throws ValidationException, DatabaseException {
        LocalDate date;
        try {
            date = LocalDate.parse(ValidationUtil.requireNonBlank(targetDateRaw, "Target tanggal"));
        } catch (Exception e) {
            throw new ValidationException("Format tanggal milestone harus YYYY-MM-DD.");
        }
        TimelineMilestone milestone = new TimelineMilestone(
                ValidationUtil.generateId("MLS"),
                programId,
                ValidationUtil.requireNonBlank(stepName, "Nama langkah timeline"),
                date,
                false
        );
        mentorshipDAO.insertMilestone(milestone);
    }

    public void toggleMilestone(String milestoneId, boolean completed) throws DatabaseException {
        mentorshipDAO.toggleMilestone(milestoneId, completed);
    }

    public void deleteMilestone(String milestoneId) throws DatabaseException {
        mentorshipDAO.deleteMilestoneById(milestoneId);
    }
}
