package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.LearningResource;
import com.gagasinaja.model.User;
import com.gagasinaja.service.ResourceService;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet Pusat Sumber Belajar (EssayModule & EssayTemplate) dengan kontrol akses paket.
 */
// [PBO - INHERITANCE (extends BaseServlet) & POLYMORPHISM (LearningResource)]: Mengelola akses & CRUD modul/template LMS.
@WebServlet("/resources")
public class ResourceServlet extends BaseServlet {

    private final ResourceService resourceService = new ResourceService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;

        try {
            List<LearningResource> resources = resourceService.getAllResources();
            Map<String, Boolean> accessMap = new HashMap<>();
            for (LearningResource res : resources) {
                accessMap.put(res.getResourceId(), resourceService.canUserAccess(user, res));
            }
            req.setAttribute("resources", resources);
            req.setAttribute("accessMap", accessMap);
            render(req, resp, "resources");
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
            requireRole(user, "ADMIN", "MENTOR");
            if ("create".equalsIgnoreCase(action)) {
                int order = parseIntOrDefault(req.getParameter("moduleOrder"), 1);
                int duration = parseIntOrDefault(req.getParameter("durationMinutes"), 30);
                boolean prem = "true".equalsIgnoreCase(req.getParameter("premiumOnly"))
                        || "on".equalsIgnoreCase(req.getParameter("premiumOnly"));
                resourceService.createResource(
                        req.getParameter("resourceType"),
                        req.getParameter("title"),
                        req.getParameter("category"),
                        req.getParameter("description"),
                        req.getParameter("fileUrl"),
                        prem,
                        order,
                        duration,
                        req.getParameter("formatType"),
                        req.getParameter("essayStyle"),
                        user.getUserId()
                );
                setFlash(req, "success", "Materi / template baru berhasil ditambahkan!");
            } else if ("update".equalsIgnoreCase(action)) {
                boolean prem = "true".equalsIgnoreCase(req.getParameter("premiumOnly"))
                        || "on".equalsIgnoreCase(req.getParameter("premiumOnly"));
                resourceService.updateResource(
                        req.getParameter("resourceId"),
                        req.getParameter("title"),
                        req.getParameter("category"),
                        req.getParameter("description"),
                        req.getParameter("fileUrl"),
                        prem
                );
                setFlash(req, "success", "Sumber belajar berhasil diperbarui!");
            } else if ("delete".equalsIgnoreCase(action)) {
                resourceService.deleteResource(req.getParameter("resourceId"));
                setFlash(req, "success", "Sumber belajar berhasil dihapus.");
            }
        } catch (UnauthorizedException | ValidationException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/resources");
    }

    private int parseIntOrDefault(String raw, int fallback) {
        try {
            return (raw == null || raw.trim().isEmpty()) ? fallback : Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
