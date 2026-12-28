package com.gagasinaja.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Langkah penyusunan timeline pengerjaan esai hingga submission (One on One).
 * Terikat secara KOMPOSISI dengan MentorshipProgram.
 */
// [PBO - ENKAPSULASI & RELASI KOMPOSISI (MentorshipProgram -> TimelineMilestone)]:
// Target pengerjaan esai yang hanya hidup selama MentorshipProgram ada.
public class TimelineMilestone implements Serializable {

    private final String milestoneId;
    private final String programId; // [PBO - KOMPOSISI]: ID program induk.
    private String stepName;
    private LocalDate targetDate;
    private boolean completed;

    public TimelineMilestone(String milestoneId, String programId, String stepName,
                             LocalDate targetDate, boolean completed) {
        this.milestoneId = milestoneId;
        this.programId = programId;
        this.stepName = stepName;
        this.targetDate = targetDate;
        this.completed = completed;
    }

    public String getMilestoneId() { return milestoneId; }
    public String getProgramId() { return programId; }
    public String getStepName() { return stepName; }
    public void setStepName(String stepName) { this.stepName = stepName; }
    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}
