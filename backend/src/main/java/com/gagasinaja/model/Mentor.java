package com.gagasinaja.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Subclass User untuk Mentor pendamping dan reviewer naskah esai.
 * Menggunakan Java Collection Set<String> agar tag keahlian tidak duplikat.
 */
// [PBO - INHERITANCE (extends User)]: Subclass khusus untuk pembimbing esai yang mewarisi sifat dari User.
public class Mentor extends User {

    // [PBO - COLLECTION (Set<String>) & ENKAPSULASI]: HashSet otomatis mencegah tag keahlian yang sama tersimpan ganda.
    private final Set<String> expertiseTags;
    private String bio;

    // [PBO - CONSTRUCTOR]: Meneruskan data akun dasar ke induk User via 'super(...)'.
    public Mentor(String userId, String fullName, String email, String passwordHash,
                  String phoneWhatsApp, boolean active, Set<String> expertiseTags, String bio) {
        super(userId, fullName, email, passwordHash, phoneWhatsApp, active);
        this.expertiseTags = (expertiseTags != null) ? new HashSet<>(expertiseTags) : new HashSet<>();
        this.bio = bio;
    }

    // [PBO - METHOD OVERRIDING (@Override)]: Perilaku khusus Mentor untuk method abstrak warisan User.
    @Override
    public String getRoleName() {
        return "MENTOR";
    }

    @Override
    public String getDashboardPath() {
        return "/dashboard";
    }

    @Override
    public List<String> getRolePermissions() {
        return Arrays.asList("REVIEW_ESSAY", "MANAGE_MENTORSHIP_SESSIONS", "MANAGE_TIMELINE", "CREATE_RESOURCE");
    }

    public boolean hasExpertise(String tag) {
        if (tag == null) {
            return false;
        }
        for (String t : expertiseTags) {
            if (t.equalsIgnoreCase(tag.trim())) {
                return true;
            }
        }
        return false;
    }

    public void addExpertiseTag(String tag) {
        if (tag != null && !tag.trim().isEmpty()) {
            expertiseTags.add(tag.trim());
        }
    }

    public Set<String> getExpertiseTags() {
        return Collections.unmodifiableSet(expertiseTags);
    }

    public String getExpertiseCsv() {
        return String.join(",", expertiseTags);
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
