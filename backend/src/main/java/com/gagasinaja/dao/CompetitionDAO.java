package com.gagasinaja.dao;

import com.gagasinaja.contract.CrudRepository;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.model.Competition;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO untuk katalog kompetisi esai (Competition Hub) dengan operasi penuh CRUD.
 */
// [PBO - INTERFACE REALIZATION & JDBC]: Mengimplementasikan kontrak CrudRepository khusus untuk entitas Competition.
public class CompetitionDAO implements CrudRepository<Competition, String> {

    // [PBO - OVERRIDING & JDBC PreparedStatement]: Simpan data lomba baru lewat parameter '?' agar aman.
    @Override
    public void save(Competition comp) throws DatabaseException {
        String sql = "INSERT INTO competitions (competition_id, title, organizer, theme, target_level, "
                + "scope_level, fee, deadline, official_url, description, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, comp.getCompetitionId());
            ps.setString(2, comp.getTitle());
            ps.setString(3, comp.getOrganizer());
            ps.setString(4, comp.getTheme());
            ps.setString(5, comp.getTargetLevel());
            ps.setString(6, comp.getScopeLevel());
            ps.setDouble(7, comp.getFee());
            ps.setDate(8, Date.valueOf(comp.getDeadline()));
            ps.setString(9, comp.getOfficialUrl());
            ps.setString(10, comp.getDescription());
            ps.setString(11, comp.getCreatedBy());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambahkan kompetisi: " + e.getMessage(), e);
        }
    }

    @Override
    public Competition findById(String competitionId) throws DatabaseException {
        String sql = "SELECT * FROM competitions WHERE competition_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, competitionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari kompetisi: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Competition> findAll() throws DatabaseException {
        String sql = "SELECT * FROM competitions ORDER BY deadline ASC";
        List<Competition> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat daftar kompetisi: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Competition comp) throws DatabaseException {
        String sql = "UPDATE competitions SET title = ?, organizer = ?, theme = ?, target_level = ?, "
                + "scope_level = ?, fee = ?, deadline = ?, official_url = ?, description = ? "
                + "WHERE competition_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, comp.getTitle());
            ps.setString(2, comp.getOrganizer());
            ps.setString(3, comp.getTheme());
            ps.setString(4, comp.getTargetLevel());
            ps.setString(5, comp.getScopeLevel());
            ps.setDouble(6, comp.getFee());
            ps.setDate(7, Date.valueOf(comp.getDeadline()));
            ps.setString(8, comp.getOfficialUrl());
            ps.setString(9, comp.getDescription());
            ps.setString(10, comp.getCompetitionId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui data kompetisi: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String competitionId) throws DatabaseException {
        String sql = "DELETE FROM competitions WHERE competition_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, competitionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus kompetisi: " + e.getMessage(), e);
        }
    }

    private Competition mapRow(ResultSet rs) throws SQLException {
        Date d = rs.getDate("deadline");
        return new Competition(
                rs.getString("competition_id"),
                rs.getString("title"),
                rs.getString("organizer"),
                rs.getString("theme"),
                rs.getString("target_level"),
                rs.getString("scope_level"),
                rs.getDouble("fee"),
                d != null ? d.toLocalDate() : java.time.LocalDate.now(),
                rs.getString("official_url"),
                rs.getString("description"),
                rs.getString("created_by")
        );
    }
}
