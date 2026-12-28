package com.gagasinaja.dao;

import com.gagasinaja.contract.CrudRepository;
import com.gagasinaja.exception.DatabaseException;
import com.gagasinaja.model.EssayModule;
import com.gagasinaja.model.EssayTemplate;
import com.gagasinaja.model.LearningResource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC DAO untuk Pusat Sumber Belajar (EssayModule & EssayTemplate).
 */
// [PBO - INTERFACE REALIZATION & POLYMORPHISM]: Memetakan abstraksi LearningResource (EssayModule / EssayTemplate) ke SQL.
public class ResourceDAO implements CrudRepository<LearningResource, String> {

    // [PBO - METHOD OVERRIDING & instanceof]: Menyimpan modul atau template berbeda secara polimorfik ke 1 tabel.
    @Override
    public void save(LearningResource res) throws DatabaseException {
        String sql = "INSERT INTO learning_resources (resource_id, title, resource_type, category, description, "
                + "file_url, premium_only, module_order, duration_minutes, format_type, essay_style, created_by) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, res.getResourceId());
            ps.setString(2, res.getTitle());
            ps.setString(3, res.getResourceType());
            ps.setString(4, res.getCategory());
            ps.setString(5, res.getDescription());
            ps.setString(6, res.getFileUrl());
            ps.setBoolean(7, res.isPremiumOnly());

            if (res instanceof EssayModule) {
                EssayModule mod = (EssayModule) res;
                ps.setInt(8, mod.getModuleOrder());
                ps.setInt(9, mod.getDurationMinutes());
                ps.setNull(10, java.sql.Types.VARCHAR);
                ps.setNull(11, java.sql.Types.VARCHAR);
            } else if (res instanceof EssayTemplate) {
                EssayTemplate tpl = (EssayTemplate) res;
                ps.setNull(8, java.sql.Types.INTEGER);
                ps.setNull(9, java.sql.Types.INTEGER);
                ps.setString(10, tpl.getFormatType());
                ps.setString(11, tpl.getEssayStyle());
            }
            ps.setString(12, res.getCreatedBy());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan materi/template: " + e.getMessage(), e);
        }
    }

    @Override
    public LearningResource findById(String resourceId) throws DatabaseException {
        String sql = "SELECT * FROM learning_resources WHERE resource_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, resourceId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari sumber belajar: " + e.getMessage(), e);
        }
    }

    @Override
    public List<LearningResource> findAll() throws DatabaseException {
        String sql = "SELECT * FROM learning_resources ORDER BY resource_type ASC, module_order ASC, created_at DESC";
        List<LearningResource> list = new ArrayList<>();
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memuat sumber belajar: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(LearningResource res) throws DatabaseException {
        String sql = "UPDATE learning_resources SET title = ?, category = ?, description = ?, file_url = ?, "
                + "premium_only = ?, module_order = ?, duration_minutes = ?, format_type = ?, essay_style = ? "
                + "WHERE resource_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, res.getTitle());
            ps.setString(2, res.getCategory());
            ps.setString(3, res.getDescription());
            ps.setString(4, res.getFileUrl());
            ps.setBoolean(5, res.isPremiumOnly());
            if (res instanceof EssayModule) {
                EssayModule mod = (EssayModule) res;
                ps.setInt(6, mod.getModuleOrder());
                ps.setInt(7, mod.getDurationMinutes());
                ps.setNull(8, java.sql.Types.VARCHAR);
                ps.setNull(9, java.sql.Types.VARCHAR);
            } else if (res instanceof EssayTemplate) {
                EssayTemplate tpl = (EssayTemplate) res;
                ps.setNull(6, java.sql.Types.INTEGER);
                ps.setNull(7, java.sql.Types.INTEGER);
                ps.setString(8, tpl.getFormatType());
                ps.setString(9, tpl.getEssayStyle());
            }
            ps.setString(10, res.getResourceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah sumber belajar: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteById(String resourceId) throws DatabaseException {
        String sql = "DELETE FROM learning_resources WHERE resource_id = ?";
        try (Connection conn = DBConnectionManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, resourceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus sumber belajar: " + e.getMessage(), e);
        }
    }

    private LearningResource mapRow(ResultSet rs) throws SQLException {
        String type = rs.getString("resource_type");
        if ("TEMPLATE".equalsIgnoreCase(type)) {
            return new EssayTemplate(
                    rs.getString("resource_id"),
                    rs.getString("title"),
                    rs.getString("category"),
                    rs.getString("description"),
                    rs.getString("file_url"),
                    rs.getBoolean("premium_only"),
                    rs.getString("created_by"),
                    rs.getString("format_type"),
                    rs.getString("essay_style")
            );
        }
        return new EssayModule(
                rs.getString("resource_id"),
                rs.getString("title"),
                rs.getString("category"),
                rs.getString("description"),
                rs.getString("file_url"),
                rs.getBoolean("premium_only"),
                rs.getString("created_by"),
                rs.getInt("module_order"),
                rs.getInt("duration_minutes")
        );
    }
}
