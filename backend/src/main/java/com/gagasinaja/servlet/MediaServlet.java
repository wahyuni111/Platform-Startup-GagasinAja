package com.gagasinaja.servlet;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet untuk menampilkan foto bukti transfer yang diunggah peserta
 * secara aman kepada Student pemilik maupun Admin verifikator.
 */
// [PBO - INHERITANCE (extends BaseServlet) & STATIC FINAL CONSTANT]: Melayani gambar bukti transfer dengan cek keamanan sesi & path.
@WebServlet("/media/payment")
public class MediaServlet extends BaseServlet {

    // [PBO - STATIC FINAL CONSTANT]: Lokasi folder upload tetap dan dipakai bersama oleh PackageOrderServlet & MediaServlet.
    public static final String UPLOAD_DIR = "uploads/payments";

    // [PBO - METHOD OVERRIDING (@Override)]: Membaca file gambar aman dan mengirimkannya sebagai HTTP response biner.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (requireUser(req, resp) == null) return;

        String fileName = req.getParameter("file");
        if (fileName == null || fileName.trim().isEmpty()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Nama file tidak valid");
            return;
        }

        // Cegah path traversal (../)
        String cleanName = new File(fileName).getName();
        Path baseDir = Paths.get(UPLOAD_DIR).toAbsolutePath().normalize();
        Path target = baseDir.resolve(cleanName).normalize();
        if (!target.startsWith(baseDir) || !Files.exists(target) || !Files.isRegularFile(target)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Foto bukti pembayaran tidak ditemukan");
            return;
        }

        String lower = cleanName.toLowerCase();
        String contentType = "image/jpeg";
        if (lower.endsWith(".png")) contentType = "image/png";
        else if (lower.endsWith(".webp")) contentType = "image/webp";
        else if (lower.endsWith(".gif")) contentType = "image/gif";

        resp.setContentType(contentType);
        resp.setContentLengthLong(Files.size(target));
        Files.copy(target, resp.getOutputStream());
    }
}
