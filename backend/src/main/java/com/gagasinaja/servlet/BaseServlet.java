package com.gagasinaja.servlet;

import com.gagasinaja.dao.DBConnectionManager;
import com.gagasinaja.dao.PackageOrderDAO;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.model.User;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Superclass Servlet bersama untuk menangani HttpSession, otorisasi peran,
 * validasi akses LMS (payment gate), flash message, dan forwarding ke JSP.
 */
// [PBO - ABSTRACT CLASS & INHERITANCE (Multi-level)]:
// Mewarisi HttpServlet sebagai cetakan induk bersama untuk seluruh Servlet web agar kode session/otorisasi tidak diulang-ulang.
public abstract class BaseServlet extends HttpServlet {

    private final PackageOrderDAO baseOrderDAO = new PackageOrderDAO();

    // [PBO - METHOD OVERRIDING (@Override)]: Menimpa method bawaan Tomcat saat Servlet pertama kali dimuat.
    @Override
    public void init() throws ServletException {
        super.init();
        try {
            DBConnectionManager.getInstance().ensureSchemaAndSeed();
        } catch (DatabaseException e) {
            log("Peringatan saat inisialisasi DB: " + e.getMessage(), e);
        }
    }

    protected void ensureDatabaseReady() throws DatabaseException {
        DBConnectionManager.getInstance().ensureSchemaAndSeed();
    }

    // [PBO - HTTPSESSION & PROTECTED MODIFIER]: Bisa dipanggil seluruh servlet anak untuk mengambil User yang sedang login di sesi HTTP.
    protected User getLoggedUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute("currentUser");
        return (obj instanceof User) ? (User) obj : null;
    }

    protected User requireUser(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = getLoggedUser(req);
        if (user == null) {
            // Simpan tujuan checkout dari Landing Page agar setelah login/daftar langsung kembali
            String qs = req.getQueryString();
            if ("/orders".equals(req.getServletPath()) && qs != null && !qs.isEmpty()) {
                req.getSession(true).setAttribute("pendingCheckoutQuery", qs);
            }
            setFlash(req, "error", "Masuk atau daftar terlebih dahulu (10 detik!) untuk melanjutkan pemesanan & akses LMS.");
            resp.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    protected void requireRole(User user, String... allowedRoles) throws UnauthorizedException {
        for (String role : allowedRoles) {
            if (user.getRoleName().equalsIgnoreCase(role)) {
                return;
            }
        }
        throw new UnauthorizedException("Akses ditolak. Fitur ini tidak tersedia untuk peran " + user.getRoleName() + ".");
    }

    // [PBO - PAYMENT GATE & OTORISASI]: Membuka akses fitur LMS hanya jika Admin/Mentor atau Student sudah punya paket tervalidasi.
    protected boolean isLmsUnlocked(User user) throws DatabaseException {
        if (user == null) return false;
        if ("ADMIN".equalsIgnoreCase(user.getRoleName()) || "MENTOR".equalsIgnoreCase(user.getRoleName())) {
            return true;
        }
        return !baseOrderDAO.findActivePackagesByStudent(user.getUserId()).isEmpty();
    }

    protected void setFlash(HttpServletRequest req, String type, String message) {
        HttpSession session = req.getSession(true);
        session.setAttribute("flashType", type);
        session.setAttribute("flashMessage", message);
    }

    protected void consumeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Object type = session.getAttribute("flashType");
            Object msg = session.getAttribute("flashMessage");
            if (msg != null) {
                req.setAttribute("flashType", type);
                req.setAttribute("flashMessage", msg);
                session.removeAttribute("flashType");
                session.removeAttribute("flashMessage");
            }
        }
    }

    protected void render(HttpServletRequest req, HttpServletResponse resp, String viewName)
            throws ServletException, IOException {
        consumeFlash(req);
        User user = getLoggedUser(req);
        req.setAttribute("currentUser", user);
        if (user != null) {
            try {
                if ("STUDENT".equalsIgnoreCase(user.getRoleName())) {
                    List<String> activePkgs = baseOrderDAO.findActivePackagesByStudent(user.getUserId());
                    req.setAttribute("activePackages", activePkgs);
                    req.setAttribute("lmsUnlocked", !activePkgs.isEmpty());
                } else {
                    req.setAttribute("activePackages", Collections.emptyList());
                    req.setAttribute("lmsUnlocked", true);
                }
            } catch (DatabaseException e) {
                req.setAttribute("lmsUnlocked", false);
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/" + viewName + ".jsp").forward(req, resp);
    }
}
