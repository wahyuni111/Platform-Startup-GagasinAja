package com.gagasinaja.servlet;

import com.gagasinaja.exception.AuthenticationException;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.Student;
import com.gagasinaja.model.User;
import com.gagasinaja.service.AuthService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet autentikasi, registrasi cepat Pelajar/Mahasiswa, manajemen HttpSession, dan profil.
 */
// [PBO - INHERITANCE (extends BaseServlet) & HTTPSESSION]: Mengatur login/register/logout/profile dan menyimpan user di sesi HTTP.
@WebServlet(urlPatterns = {"/login", "/register", "/logout", "/profile"})
public class AuthServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    // [PBO - METHOD OVERRIDING (@Override)]: Memproses request HTTP GET serta menghapus session saat logout.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            setFlash(req, "success", "Kamu berhasil keluar dari sesi.");
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        if ("/register".equals(path)) {
            render(req, resp, "register");
            return;
        }
        if ("/profile".equals(path)) {
            if (requireUser(req, resp) == null) return;
            render(req, resp, "profile");
            return;
        }
        if (getLoggedUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        render(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();

        try {
            ensureDatabaseReady();
            if ("/login".equals(path)) {
                User user = authService.login(req.getParameter("email"), req.getParameter("password"));
                HttpSession session = req.getSession(true);
                session.setAttribute("currentUser", user);
                session.setAttribute("userRole", user.getRoleName());
                setFlash(req, "success", "Selamat datang kembali, " + user.getFullName() + "!");
                redirectAfterAuth(req, resp, session, user.getDashboardPath());
                return;
            }

            if ("/register".equals(path)) {
                Student student = authService.registerStudent(
                        req.getParameter("fullName"),
                        req.getParameter("email"),
                        req.getParameter("password"),
                        req.getParameter("phoneWhatsApp"),
                        req.getParameter("educationLevel"),
                        req.getParameter("institution")
                );
                HttpSession session = req.getSession(true);
                session.setAttribute("currentUser", student);
                session.setAttribute("userRole", student.getRoleName());
                setFlash(req, "success", "Akun berhasil dibuat! Sekarang kamu bisa langsung memilih paket atau masuk Gagasin LMS.");
                redirectAfterAuth(req, resp, session, student.getDashboardPath());
                return;
            }

            if ("/profile".equals(path)) {
                User user = requireUser(req, resp);
                if (user == null) return;
                String action = req.getParameter("action");
                if ("deactivate".equalsIgnoreCase(action)) {
                    authService.toggleUserActive(user.getUserId(), false);
                    HttpSession session = req.getSession(false);
                    if (session != null) session.invalidate();
                    setFlash(req, "success", "Akun kamu telah dinonaktifkan.");
                    resp.sendRedirect(req.getContextPath() + "/login");
                    return;
                }
                authService.updateProfile(
                        user,
                        req.getParameter("fullName"),
                        req.getParameter("phoneWhatsApp"),
                        req.getParameter("educationLevel"),
                        req.getParameter("institution"),
                        req.getParameter("bio"),
                        req.getParameter("expertiseTags"),
                        req.getParameter("newPassword")
                );
                req.getSession().setAttribute("currentUser", user);
                setFlash(req, "success", "Profil berhasil diperbarui!");
                resp.sendRedirect(req.getContextPath() + "/profile");
            }
        } catch (ValidationException | AuthenticationException e) {
            setFlash(req, "error", e.getMessage());
            resp.sendRedirect(req.getContextPath() + path);
        } catch (DatabaseException e) {
            setFlash(req, "error", "Kesalahan database: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + path);
        }
    }

    private void redirectAfterAuth(HttpServletRequest req, HttpServletResponse resp, HttpSession session, String defaultPath)
            throws IOException {
        Object pending = session.getAttribute("pendingCheckoutQuery");
        if (pending != null) {
            session.removeAttribute("pendingCheckoutQuery");
            resp.sendRedirect(req.getContextPath() + "/orders?" + pending.toString());
            return;
        }
        resp.sendRedirect(req.getContextPath() + defaultPath);
    }
}
