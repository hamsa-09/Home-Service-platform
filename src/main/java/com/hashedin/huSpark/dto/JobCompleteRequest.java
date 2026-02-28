  package com.hashedin.huSpark.dto;

public class JobCompleteRequest {
    private Integer actualDurationMinutes;
    private String notes;

    public Integer getActualDurationMinutes() { return actualDurationMinutes; }
    public void setActualDurationMinutes(Integer actualDurationMinutes) { this.actualDurationMinutes = actualDurationMinutes; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
