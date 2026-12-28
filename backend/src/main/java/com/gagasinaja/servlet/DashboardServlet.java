package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.model.User;
import com.gagasinaja.service.AuthService;
import com.gagasinaja.service.ChatService;
import com.gagasinaja.service.CompetitionService;
import com.gagasinaja.service.MentorshipService;
import com.gagasinaja.service.OrderService;
import com.gagasinaja.service.SubmissionService;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet Dashboard LMS berbasis peran (Student, Mentor, Admin).
 */
// [PBO - INHERITANCE (extends BaseServlet) & POLYMORPHISM]: Mengarahkan tampilan dashboard sesuai peran (Admin/Mentor/Student).
@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    private final AuthService authService = new AuthService();
    private final OrderService orderService = new OrderService();
    private final CompetitionService competitionService = new CompetitionService();
    private final SubmissionService submissionService = new SubmissionService();
    private final MentorshipService mentorshipService = new MentorshipService();
    private final ChatService chatService = new ChatService();

    // [PBO - METHOD OVERRIDING (@Override) & COLLECTION Map]: Mengirim metrik dashboard menggunakan HashMap ke halaman JSP.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;

        try {
            ensureDatabaseReady();
            User fresh = authService.findById(user.getUserId());
            if (fresh != null) {
                user = fresh;
                req.getSession().setAttribute("currentUser", user);
            }

            Map<String, Object> metrics = new HashMap<>();
            if ("ADMIN".equalsIgnoreCase(user.getRoleName())) {
                req.setAttribute("allOrders", orderService.findAllOrders());
                req.setAttribute("allUsers", authService.findAllUsers());
                req.setAttribute("mentors", authService.findAllMentors());
                req.setAttribute("competitions", competitionService.getAllCompetitions());
                metrics.put("totalOrders", orderService.findAllOrders().size());
                metrics.put("totalUsers", authService.findAllUsers().size());
                metrics.put("totalSubmissions", submissionService.findAll().size());
                req.setAttribute("metrics", metrics);
                render(req, resp, "admin-dashboard");
                return;
            }

            if ("MENTOR".equalsIgnoreCase(user.getRoleName())) {
                req.setAttribute("submissions", submissionService.findForMentor(user.getUserId()));
                req.setAttribute("programs", mentorshipService.getProgramsForMentor(user.getUserId()));
                req.setAttribute("chatRooms", chatService.getAccessibleRooms(user));
                metrics.put("queueCount", submissionService.findForMentor(user.getUserId()).size());
                metrics.put("programCount", mentorshipService.getProgramsForMentor(user.getUserId()).size());
                metrics.put("roomCount", chatService.getAccessibleRooms(user).size());
                req.setAttribute("metrics", metrics);
                render(req, resp, "mentor-dashboard");
                return;
            }

            // STUDENT LMS Hub
            req.setAttribute("orders", orderService.findOrdersByStudent(user.getUserId()));
            req.setAttribute("activePackages", orderService.findActivePackages(user.getUserId()));
            req.setAttribute("submissions", submissionService.findByStudent(user.getUserId()));
            req.setAttribute("programs", mentorshipService.getProgramsForStudent(user.getUserId()));
            req.setAttribute("competitions", competitionService.getAllCompetitions());
            req.setAttribute("chatRooms", chatService.getAccessibleRooms(user));
            metrics.put("activeCount", orderService.findActivePackages(user.getUserId()).size());
            metrics.put("submissionCount", submissionService.findByStudent(user.getUserId()).size());
            req.setAttribute("metrics", metrics);
            render(req, resp, "student-dashboard");
        } catch (DatabaseException e) {
            setFlash(req, "error", e.getMessage());
            render(req, resp, "landing");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;

        try {
            requireRole(user, "ADMIN");
            String action = req.getParameter("action");
            String targetUserId = req.getParameter("userId");
            if ("delete_user".equals(action) && targetUserId != null && !targetUserId.equals(user.getUserId())) {
                authService.deleteUser(targetUserId);
                setFlash(req, "success", "Pengguna berhasil dihapus dari sistem.");
            } else if ("toggle_user".equals(action) && targetUserId != null) {
                boolean nextActive = Boolean.parseBoolean(req.getParameter("active"));
                authService.toggleUserActive(targetUserId, nextActive);
                setFlash(req, "success", "Status pengguna berhasil diperbarui.");
            }
        } catch (UnauthorizedException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
