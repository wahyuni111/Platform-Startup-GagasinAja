package com.gagasinaja.model;

import java.util.Arrays;
import java.util.List;

/**
 * Subclass User untuk Tim / Admin operasional Gagasin.Aja.
 */
// [PBO - INHERITANCE (extends User)]: Subclass khusus tim pengelola Gagasin.Aja.
public class Admin extends User {

    // [PBO - ENKAPSULASI (private)]: Data divisi admin hanya boleh diubah lewat setter resmi.
    private String adminDivision;

    // [PBO - CONSTRUCTOR]: Inisialisasi akun Admin dengan meneruskan field dasar ke superclass User.
    public Admin(String userId, String fullName, String email, String passwordHash,
                 String phoneWhatsApp, boolean active, String adminDivision) {
        super(userId, fullName, email, passwordHash, phoneWhatsApp, active);
        this.adminDivision = (adminDivision == null || adminDivision.isEmpty()) ? "Operasional" : adminDivision;
    }

    // [PBO - METHOD OVERRIDING (@Override)]: Identitas peran khusus ADMIN.
    @Override
    public String getRoleName() {
        return "ADMIN";
    }

    @Override
    public String getDashboardPath() {
        return "/dashboard";
    }

    @Override
    public List<String> getRolePermissions() {
        return Arrays.asList("VERIFY_PAYMENT", "ASSIGN_MENTOR", "CRUD_COMPETITION", "CRUD_RESOURCE", "CRUD_WHATSAPP_GROUP", "MANAGE_USERS");
    }

    public String getAdminDivision() {
        return adminDivision;
    }

    public void setAdminDivision(String adminDivision) {
        this.adminDivision = adminDivision;
    }
}
