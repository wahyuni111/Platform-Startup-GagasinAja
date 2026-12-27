package com.gagasinaja.model;

import com.gagasinaja.util.PasswordUtil;
import java.io.Serializable;
import java.util.List;

/**
 * Abstract superclass untuk seluruh aktor pengguna yang login ke Gagasin.Aja.
 * Menerapkan konsep: Abstract Class, Inheritance, Encapsulation, Access Modifier,
 * Constructor, Final Method, dan Runtime Polymorphism (Method Overriding).
 */
public abstract class User implements Serializable {

    protected final String userId;
    protected String fullName;
    protected String email;
    private String passwordHash;
    protected String phoneWhatsApp;
    protected boolean active;

    protected User(String userId, String fullName, String email, String passwordHash, String phoneWhatsApp, boolean active) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.phoneWhatsApp = phoneWhatsApp;
        this.active = active;
    }

    /**
     * Final method: aturan verifikasi password dikunci agar tidak bisa diubah subclass.
     */
    public final boolean verifyPassword(String rawPassword) {
        return active && PasswordUtil.verify(rawPassword, this.passwordHash);
    }

    public void changePassword(String newRawPassword) {
        if (newRawPassword == null || newRawPassword.trim().length() < 6) {
            throw new IllegalArgumentException("Password baru minimal 6 karakter.");
        }
        this.passwordHash = PasswordUtil.hashPassword(newRawPassword.trim());
    }

    public abstract String getRoleName();

    public abstract String getDashboardPath();

    public abstract List<String> getRolePermissions();

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getPhoneWhatsApp() {
        return phoneWhatsApp;
    }

    public void setPhoneWhatsApp(String phoneWhatsApp) {
        this.phoneWhatsApp = phoneWhatsApp;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
