package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.QuotaExceededException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.EssaySubmission;
import com.gagasinaja.model.User;
import com.gagasinaja.service.CompetitionService;
import com.gagasinaja.service.SubmissionService;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet Ruang Kerja Esai LMS (dikunci hingga pembayaran divalidasi Admin).
 */
// [PBO - INHERITANCE (extends BaseServlet), PAYMENT GATE & EXCEPTION CATCHING]:
// Mengunci ruang esai lewat isLmsUnlocked() dan menangkap custom exception ke pesan UI.
@WebServlet("/submissions")
public class SubmissionServlet extends BaseServlet {

    private final SubmissionService submissionService = new SubmissionService();
    private final CompetitionService competitionService = new CompetitionService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;

        try {
            if (!isLmsUnlocked(user)) {
                render(req, resp, "submissions");
                return;
            }
            List<EssaySubmission> list;
            if ("ADMIN".equalsIgnoreCase(user.getRoleName())) {
                list = submissionService.findAll();
            } else if ("MENTOR".equalsIgnoreCase(user.getRoleName())) {
                list = submissionService.findForMentor(user.getUserId());
            } else {
                list = submissionService.findByStudent(user.getUserId());
            }
            req.setAttribute("submissions", list);
            req.setAttribute("competitions", competitionService.getAllCompetitions());
            render(req, resp, "submissions");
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
                throw new UnauthorizedException("Akses Ruang Esai LMS terbuka setelah pembayaranmu divalidasi Admin.");
            }
            if ("create".equalsIgnoreCase(action)) {
                requireRole(user, "STUDENT");
                int pages = Integer.parseInt(req.getParameter("pageCount").trim());
                submissionService.submitNewEssay(
                        user,
                        req.getParameter("title"),
                        req.getParameter("draftUrl"),
                        pages,
                        req.getParameter("submissionType"),
                        req.getParameter("competitionId")
                );
                setFlash(req, "success", "Draf esai berhasil dikumpulkan dan siap direview mentor!");
            } else if ("revise".equalsIgnoreCase(action)) {
                requireRole(user, "STUDENT");
                int newPages = 0;
                String rawPages = req.getParameter("newPageCount");
                if (rawPages != null && !rawPages.trim().isEmpty()) {
                    newPages = Integer.parseInt(rawPages.trim());
                }
                submissionService.submitRevision(
                        user.getUserId(),
                        req.getParameter("submissionId"),
                        req.getParameter("newDraftUrl"),
                        req.getParameter("note"),
                        newPages
                );
                setFlash(req, "success", "Revisi naskah berhasil dikirim! Kuota revisi telah diperbarui.");
            } else if ("update".equalsIgnoreCase(action)) {
                int pages = 0;
                String rawPages = req.getParameter("pageCount");
                if (rawPages != null && !rawPages.trim().isEmpty()) {
                    pages = Integer.parseInt(rawPages.trim());
                }
                submissionService.updateSubmissionMetadata(
                        user.getUserId(),
                        user.getRoleName(),
                        req.getParameter("submissionId"),
                        req.getParameter("title"),
                        req.getParameter("draftUrl"),
                        pages
                );
                setFlash(req, "success", "Detail draf esai berhasil diperbarui.");
            } else if ("delete".equalsIgnoreCase(action)) {
                submissionService.deleteSubmission(user.getUserId(), user.getRoleName(), req.getParameter("submissionId"));
                setFlash(req, "success", "Draf esai beserta riwayat review-nya berhasil dihapus.");
            } else if ("review".equalsIgnoreCase(action)) {
                requireRole(user, "MENTOR", "ADMIN");
                int score = Integer.parseInt(req.getParameter("score").trim());
                submissionService.addReview(
                        user,
                        req.getParameter("submissionId"),
                        score,
                        req.getParameter("feedbackNotes"),
                        req.getParameter("reviewedFileUrl"),
                        req.getParameter("nextStatus")
                );
                setFlash(req, "success", "Review & feedback esai berhasil disimpan.");
            }
        } catch (NumberFormatException e) {
            setFlash(req, "error", "Angka halaman/skor harus berupa bilangan bulat yang valid.");
        } catch (QuotaExceededException | ValidationException | UnauthorizedException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/submissions");
    }
}
