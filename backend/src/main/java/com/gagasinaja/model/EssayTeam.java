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
public class EssayTeam implements Serializable {

    private final String teamId;
    private String teamName;
    private final String leaderId;
    private final List<TeamMember> members;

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

    public void addMember(Student student) {
        if (student != null) {
            this.members.add(new TeamMember(student.getUserId(), student.getFullName(), student.getInstitution()));
        }
    }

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
