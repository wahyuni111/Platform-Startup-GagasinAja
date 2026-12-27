package com.gagasinaja.model;

import java.util.Arrays;
import java.util.List;

/**
 * Subclass User untuk Tim / Admin operasional Gagasin.Aja.
 */
public class Admin extends User {

    private String adminDivision;

    public Admin(String userId, String fullName, String email, String passwordHash,
                 String phoneWhatsApp, boolean active, String adminDivision) {
        super(userId, fullName, email, passwordHash, phoneWhatsApp, active);
        this.adminDivision = (adminDivision == null || adminDivision.isEmpty()) ? "Operasional" : adminDivision;
    }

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
