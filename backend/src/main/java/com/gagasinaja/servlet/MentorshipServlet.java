package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.QuotaExceededException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.MentorshipProgram;
import com.gagasinaja.model.User;
import com.gagasinaja.service.MentorshipService;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet Program Mentoring LMS (3x Sesi @1 Jam & Timeline Submission One on One).
 */
// [PBO - INHERITANCE (extends BaseServlet) & PAYMENT GATE]: Mengatur jadwal 3 sesi & timeline setelah pembayaran tervalidasi.
@WebServlet("/mentorship")
public class MentorshipServlet extends BaseServlet {

    private final MentorshipService mentorshipService = new MentorshipService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;

        try {
            if (!isLmsUnlocked(user)) {
                render(req, resp, "mentorship");
                return;
            }
            List<MentorshipProgram> programs;
            if ("ADMIN".equalsIgnoreCase(user.getRoleName())) {
                programs = mentorshipService.getAllPrograms();
            } else if ("MENTOR".equalsIgnoreCase(user.getRoleName())) {
                programs = mentorshipService.getProgramsForMentor(user.getUserId());
            } else {
                programs = mentorshipService.getProgramsForStudent(user.getUserId());
            }
            req.setAttribute("programs", programs);
            render(req, resp, "mentorship");
        } catch (DatabaseException e) {
            setFlash(req, "error", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/dashboard");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = requireUser(req, resp);
        if (user == null) return;

        String action = req.getParameter("action");
        try {
            if (!isLmsUnlocked(user)) {
                throw new UnauthorizedException("Akses Program Mentoring LMS baru terbuka setelah pembayaran divalidasi Admin.");
            }
            if ("schedule_session".equalsIgnoreCase(action)) {
                requireRole(user, "MENTOR", "ADMIN");
                mentorshipService.scheduleSession(
                        req.getParameter("programId"),
                        req.getParameter("topic"),
                        req.getParameter("scheduledAt"),
                        req.getParameter("meetingLink")
                );
                setFlash(req, "success", "Jadwal sesi pertemuan (1 jam) berhasil ditambahkan!");
            } else if ("update_session".equalsIgnoreCase(action)) {
                requireRole(user, "MENTOR", "ADMIN");
                mentorshipService.updateSessionStatus(req.getParameter("sessionId"), req.getParameter("status"));
                setFlash(req, "success", "Status sesi pertemuan berhasil diperbarui.");
            } else if ("delete_session".equalsIgnoreCase(action)) {
                requireRole(user, "MENTOR", "ADMIN");
                mentorshipService.deleteSession(req.getParameter("sessionId"));
                setFlash(req, "success", "Sesi pertemuan berhasil dihapus.");
            } else if ("add_milestone".equalsIgnoreCase(action)) {
                requireRole(user, "MENTOR", "ADMIN", "STUDENT");
                mentorshipService.addMilestone(
                        req.getParameter("programId"),
                        req.getParameter("stepName"),
                        req.getParameter("targetDate")
                );
                setFlash(req, "success", "Langkah timeline baru berhasil ditambahkan.");
            } else if ("toggle_milestone".equalsIgnoreCase(action)) {
                boolean completed = Boolean.parseBoolean(req.getParameter("completed"));
                mentorshipService.toggleMilestone(req.getParameter("milestoneId"), completed);
                setFlash(req, "success", "Progres timeline berhasil diperbarui!");
            } else if ("delete_milestone".equalsIgnoreCase(action)) {
                requireRole(user, "MENTOR", "ADMIN", "STUDENT");
                mentorshipService.deleteMilestone(req.getParameter("milestoneId"));
                setFlash(req, "success", "Item timeline berhasil dihapus.");
            }
        } catch (QuotaExceededException | ValidationException | UnauthorizedException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/mentorship");
    }
}
