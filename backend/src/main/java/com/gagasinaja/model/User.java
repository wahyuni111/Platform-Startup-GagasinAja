package com.gagasinaja.model;

import com.gagasinaja.util.PasswordUtil;
import java.io.Serializable;
import java.util.List;

/**
 * Abstract superclass untuk seluruh aktor pengguna yang login ke Gagasin.Aja.
 * Menerapkan konsep: Abstract Class, Inheritance, Encapsulation, Access Modifier,
 * Constructor, Final Method, dan Runtime Polymorphism (Method Overriding).
 */
// [PBO - ABSTRACT CLASS & SERIALIZABLE]: Class induk abstrak (tidak bisa 'new User()'), hanya diwarisi Student, Mentor, & Admin.
public abstract class User implements Serializable {

    // [PBO - ACCESS MODIFIER protected & final]: 'protected' bisa langsung dipakai class anak (subclass); 'final' mencegah userId diubah.
    protected final String userId;
    protected String fullName;
    protected String email;
    // [PBO - ENKAPSULASI (private)]: Disembunyikan ketat agar hash password tidak bisa diakses langsung dari luar atau bahkan oleh subclass.
    private String passwordHash;
    protected String phoneWhatsApp;
    protected boolean active;

    // [PBO - PROTECTED CONSTRUCTOR]: Constructor dipanggil oleh subclass lewat keyword 'super(...)'.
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
    // [PBO - FINAL METHOD]: Keyword 'final' mencegah method ini ditimpa (@Override) oleh Student/Mentor/Admin.
    public final boolean verifyPassword(String rawPassword) {
        return active && PasswordUtil.verify(rawPassword, this.passwordHash);
    }

    public void changePassword(String newRawPassword) {
        if (newRawPassword == null || newRawPassword.trim().length() < 6) {
            throw new IllegalArgumentException("Password baru minimal 6 karakter.");
        }
        this.passwordHash = PasswordUtil.hashPassword(newRawPassword.trim());
    }

    // [PBO - ABSTRACT METHOD]: Method tanpa isi; wajib diisi ulang (@Override) oleh tiap subclass sesuai perannya.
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
