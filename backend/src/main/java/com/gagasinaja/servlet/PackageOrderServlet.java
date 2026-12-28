package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.exception.UnauthorizedException;
import com.gagasinaja.exception.ValidationException;
import com.gagasinaja.model.Student;
import com.gagasinaja.model.User;
import com.gagasinaja.service.AuthService;
import com.gagasinaja.service.OrderService;
import com.gagasinaja.util.ValidationUtil;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

/**
 * Servlet pemesanan multi-paket (pilih >= 1 paket dengan penjumlahan otomatis),
 * upload foto bukti transfer (MultipartConfig), verifikasi Admin, dan hapus order.
 */
// [PBO - JAVA SERVLET (@MultipartConfig) & INHERITANCE]:
// Mewarisi BaseServlet + mendukung upload file gambar foto bukti transfer langsung dari browser.
@WebServlet("/orders")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 6 * 1024 * 1024,
        maxRequestSize = 10 * 1024 * 1024
)
public class PackageOrderServlet extends BaseServlet {

    private final OrderService orderService = new OrderService();
    private final AuthService authService = new AuthService();

    // [PBO - METHOD OVERRIDING (@Override)]: Tampilkan katalog paket dan riwayat order sesuai peran User.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = requireUser(req, resp);
        if (user == null) return;

        try {
            ensureDatabaseReady();
            req.setAttribute("packages", orderService.getCatalogPackages());
            if ("ADMIN".equalsIgnoreCase(user.getRoleName())) {
                req.setAttribute("orders", orderService.findAllOrders());
                req.setAttribute("mentors", authService.findAllMentors());
            } else {
                req.setAttribute("orders", orderService.findOrdersByStudent(user.getUserId()));
                req.setAttribute("teams", orderService.findTeamsByLeader(user.getUserId()));
            }
            render(req, resp, "orders");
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
            if ("create".equalsIgnoreCase(action)) {
                requireRole(user, "STUDENT");
                String[] pkgArr = req.getParameterValues("selectedPackages");
                List<String> selectedPackages = (pkgArr != null)
                        ? Arrays.asList(pkgArr)
                        : Collections.emptyList();

                int pages = 7;
                String pagesRaw = req.getParameter("pageCount");
                if (pagesRaw != null && !pagesRaw.trim().isEmpty()) {
                    pages = Integer.parseInt(pagesRaw.trim());
                }

                String savedPhotoName = saveUploadedPhoto(req, "proofPhoto", true);
                orderService.createMultiPackageOrder(
                        (Student) user,
                        selectedPackages,
                        pages,
                        req.getParameter("participationMode"),
                        req.getParameter("promoCode"),
                        req.getParameter("paymentMethod"),
                        savedPhotoName,
                        req.getParameter("notes"),
                        req.getParameter("teamName"),
                        req.getParameter("memberNamesCsv")
                );
                setFlash(req, "success", "Pesanan multi-paket & foto bukti transfer berhasil dikirim! Akses Gagasin LMS akan terbuka setelah divalidasi Admin.");
            } else if ("update_proof".equalsIgnoreCase(action)) {
                requireRole(user, "STUDENT");
                String savedPhotoName = saveUploadedPhoto(req, "proofPhoto", false);
                orderService.updateOrderNotesAndPhoto(
                        req.getParameter("orderId"),
                        user.getUserId(),
                        req.getParameter("notes"),
                        req.getParameter("paymentMethod"),
                        savedPhotoName
                );
                setFlash(req, "success", "Foto bukti transfer & catatan berhasil diperbarui.");
            } else if ("verify".equalsIgnoreCase(action)) {
                requireRole(user, "ADMIN");
                orderService.verifyOrderPayment(
                        req.getParameter("orderId"),
                        user.getUserId(),
                        req.getParameter("decision"),
                        req.getParameter("mentorId")
                );
                setFlash(req, "success", "Validasi pembayaran selesai! Akses Gagasin LMS & Room Chat Mentor peserta sudah diperbarui.");
            } else if ("delete".equalsIgnoreCase(action)) {
                orderService.deleteOrder(req.getParameter("orderId"), user.getUserId(), user.getRoleName());
                setFlash(req, "success", "Order (beserta item paket dan data pembayarannya) berhasil dihapus.");
            } else if ("delete_team".equalsIgnoreCase(action)) {
                orderService.deleteTeam(req.getParameter("teamId"));
                setFlash(req, "success", "Tim berhasil dibubarkan (akun peserta tetap aman - Agregasi).");
            }
        } catch (NumberFormatException e) {
            setFlash(req, "error", "Jumlah halaman harus berupa angka.");
        } catch (ValidationException | UnauthorizedException | DatabaseException e) {
            setFlash(req, "error", e.getMessage());
        }

        String returnTo = req.getParameter("returnTo");
        resp.sendRedirect(req.getContextPath() + ("dashboard".equals(returnTo) ? "/dashboard" : "/orders"));
    }

    private String saveUploadedPhoto(HttpServletRequest req, String partName, boolean required)
            throws IOException, ServletException, ValidationException {
        String contentType = req.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("multipart/")) {
            if (required) {
                throw new ValidationException("Unggah foto bukti transfer terlebih dahulu (JPG/PNG/WEBP).");
            }
            return null;
        }
        Part filePart = req.getPart(partName);
        if (filePart == null || filePart.getSize() == 0) {
            if (required) {
                throw new ValidationException("Foto bukti transfer wajib diunggah.");
            }
            return null;
        }

        String submittedName = extractSubmittedFileName(filePart);
        String lower = submittedName.toLowerCase();
        String ext = ".jpg";
        if (lower.endsWith(".png")) ext = ".png";
        else if (lower.endsWith(".webp")) ext = ".webp";
        else if (lower.endsWith(".gif")) ext = ".gif";
        else if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg")) {
            throw new ValidationException("Format file bukti transfer harus berupa gambar (JPG, PNG, atau WEBP).");
        }

        Path uploadDir = Paths.get(MediaServlet.UPLOAD_DIR).toAbsolutePath().normalize();
        Files.createDirectories(uploadDir);
        String uniqueFileName = ValidationUtil.generateId("BUKTI") + ext;
        Path dest = uploadDir.resolve(uniqueFileName);
        try (InputStream is = filePart.getInputStream()) {
            Files.copy(is, dest, StandardCopyOption.REPLACE_EXISTING);
        }
        return uniqueFileName;
    }

    private String extractSubmittedFileName(Part part) {
        String header = part.getHeader("content-disposition");
        if (header != null) {
            for (String token : header.split(";")) {
                if (token.trim().startsWith("filename")) {
                    String raw = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                    return new File(raw).getName();
                }
            }
        }
        return "bukti.jpg";
    }
}
