package com.gagasinaja.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Merepresentasikan tim lomba untuk pendaftaran paket One on One Tim (Rp80.000).
 * Contoh relasi AGREGASI: EssayTeam menghimpun Student / anggota tim,
 * namun apabila EssayTeam dihapus, akun Student tetap hidup secara independen.
 */
// [PBO - RELASI AGREGASI & COLLECTION]: EssayTeam menghimpun objek/data Student ke dalam List<TeamMember>.
// Berbeda dengan Komposisi, jika EssayTeam dibubarkan, akun Student tetap ada (tidak ikut terhapus).
public class EssayTeam implements Serializable {

    private final String teamId;
    private String teamName;
    private final String leaderId;
    private final List<TeamMember> members; // [PBO - COLLECTION (List)]: Menampung banyak anggota tim secara urut.

    // [PBO - STATIC NESTED CLASS]: Class internal khusus anggota tim yang berdiri sendiri tanpa wajib referensi objek EssayTeam.
    public static class TeamMember implements Serializable {
        private final String studentId;
        private final String memberName;
        private final String memberInstitution;

        public TeamMember(String studentId, String memberName, String memberInstitution) {
            this.studentId = studentId;
            this.memberName = memberName;
            this.memberInstitution = memberInstitution;
        }

        public String getStudentId() {
            return studentId;
        }

        public String getMemberName() {
            return memberName;
        }

        public String getMemberInstitution() {
            return memberInstitution;
        }
    }

    public EssayTeam(String teamId, String teamName, String leaderId) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.leaderId = leaderId;
        this.members = new ArrayList<>();
    }

    // [PBO - METHOD OVERLOADING 1]: Menambah anggota langsung dari objek Student (relasi Aggregation).
    public void addMember(Student student) {
        if (student != null) {
            this.members.add(new TeamMember(student.getUserId(), student.getFullName(), student.getInstitution()));
        }
    }

    // [PBO - METHOD OVERLOADING 2]: Nama method sama (addMember), parameter berbeda (nama & instansi manual).
    public void addMember(String memberName, String memberInstitution) {
        if (memberName != null && !memberName.trim().isEmpty()) {
            this.members.add(new TeamMember(null, memberName.trim(), memberInstitution));
        }
    }

    public String getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getLeaderId() {
        return leaderId;
    }

    public List<TeamMember> getMembers() {
        return Collections.unmodifiableList(members);
    }
}
