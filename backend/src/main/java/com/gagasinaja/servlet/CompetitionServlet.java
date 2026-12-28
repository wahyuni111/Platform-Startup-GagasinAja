package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.Competition;
import com.gagasinaja.model.User;
import com.gagasinaja.service.AuthService;
import com.gagasinaja.service.CompetitionService;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet Pusat Informasi Kompetisi (Competition Hub) dengan filter overloaded
 * dan operasi CRUD lengkap oleh Admin.
 */
// [PBO - INHERITANCE (extends BaseServlet) & OVERLOADING CALL]:
// Memanggil method overloaded searchCompetitions() serta menjalankan CRUD + bookmark lomba.
@WebServlet("/competitions")
public class CompetitionServlet extends BaseServlet {

    private final CompetitionService competitionService = new CompetitionService();
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ensureDatabaseReady();
            User user = getLoggedUser(req);
            if (user != null) {
                User fresh = authService.findById(user.getUserId());
                if (fresh != null) {
                    req.getSession().setAttribute("currentUser", fresh);
                }
            }

            String keyword = req.getParameter("q");
            String level = req.getParameter("level");
            boolean freeOnly = "true".equalsIgnoreCase(req.getParameter("freeOnly"));

            List<Competition> competitions;
            if ((level == null || level.isEmpty() || "ALL".equalsIgnoreCase(level)) && !freeOnly) {
                competitions = competitionService.searchCompetitions(keyword); // Overloaded 1
            } else {
                competitions = competitionService.searchCompetitions(keyword, level, freeOnly); // Overloaded 2
            }

            req.setAttribute("competitions", competitions);
            req.setAttribute("q", keyword == null ? "" : keyword);
            req.setAttribute("level", level == null ? "ALL" : level);
            req.setAttribute("freeOnly", freeOnly);
            render(req, resp, "competitions");
        } catch (DatabaseException e) {
            setFlash(req, "error", e.getMessage());
            render(req, resp, "competitions");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        User user = requireUser(req, resp);
        if (user == null) return;

        String action = req.getParameter("action");
        try {
            if ("bookmark".equalsIgnoreCase(action)) {
                requireRole(user, "STUDENT");
                boolean added = competitionService.toggleBookmark(user.getUserId(), req.getParameter("competitionId"));
                setFlash(req, "success", added ? "Lomba disimpan ke bookmark." : "Lomba dihapus dari bookmark.");
            } else if ("create".equalsIgnoreCase(action)) {
                requireRole(user, "ADMIN");
                competitionService.createCompetition(
                        req.getParameter("title"),
                        req.getParameter("organizer"),
                        req.getParameter("theme"),
                        req.getParameter("targetLevel"),
                        req.getParameter("scopeLevel"),
                        req.getParameter("fee"),
                        req.getParameter("deadline"),
                        req.getParameter("officialUrl"),
                        req.getParameter("description"),
                        user.getUserId()
                );
                setFlash(req, "success", "Informasi kompetisi baru berhasil ditambahkan!");
            } else if ("update".equalsIgnoreCase(action)) {
                requireRole(user, "ADMIN");
                competitionService.updateCompetition(
                        req.getParameter("competitionId"),
                        req.getParameter("title"),
                        req.getParameter("organizer"),
                        req.getParameter("theme"),
                        req.getParameter("targetLevel"),
                        req.getParameter("scopeLevel"),
                        req.getParameter("fee"),
                        req.getParameter("deadline"),
                        req.getParameter("officialUrl"),
                        req.getParameter("description")
                );
                setFlash(req, "success", "Data kompetisi berhasil diperbarui!");
            } else if ("delete".equalsIgnoreCase(action)) {
                requireRole(user, "ADMIN");
                competitionService.deleteCompetition(req.getParameter("competitionId"));
                setFlash(req, "success", "Kompetisi berhasil dihapus.");
            }
        } catch (UnauthorizedException | ValidationException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/competitions");
    }
}
