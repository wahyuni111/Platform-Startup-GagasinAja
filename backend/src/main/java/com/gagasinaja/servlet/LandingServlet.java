package com.gagasinaja.servlet;

import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.service.CompetitionService;
import com.gagasinaja.service.OrderService;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Servlet halaman utama publik (@gagasin.aja) berisi animasi, katalog 3 paket poster,
 * kalkulator proofreading interaktif, dan cuplikan lomba terbaru.
 */
// [PBO - JAVA SERVLET & INHERITANCE (extends BaseServlet)]: Menangani rute publik tanpa login (/home & /landing).
@WebServlet(urlPatterns = {"/home", "/landing"})
public class LandingServlet extends BaseServlet {

    private final OrderService orderService = new OrderService();
    private final CompetitionService competitionService = new CompetitionService();

    // [PBO - METHOD OVERRIDING (@Override)]: Menimpa doGet() milik HttpServlet untuk menangani request HTTP GET halaman depan.
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            ensureDatabaseReady();
            req.setAttribute("packages", orderService.getCatalogPackages());
            req.setAttribute("competitions", competitionService.getAllCompetitions());
        } catch (DatabaseException e) {
            req.setAttribute("dbWarning", e.getMessage());
        }
        render(req, resp, "landing");
    }
}
