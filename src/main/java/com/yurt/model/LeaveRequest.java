
package com.yurt.model;

import com.yurt.pattern.state.LeaveRequestState;
import com.yurt.pattern.state.PendingState;

import java.time.LocalDate;

public class LeaveRequest {

    private int id;
    private int studentId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private LeaveRequestState state;
    private String staffNote;

    public LeaveRequest(
            int id,
            int studentId,
            LocalDate startDate,
            LocalDate endDate,
            String reason
    ) {
        this.id = id;
        this.studentId = studentId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.state = new PendingState();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LeaveRequestState getState() {
        return state;
    }

    public void setState(LeaveRequestState state) {
        this.state = state;
    }

    public String getStatus() {
        return state.getStatus();
    }

    public String getStaffNote() {
        return staffNote;
    }

    public void setStaffNote(String staffNote) {
        this.staffNote = staffNote;
    }

    public void approve(String staffNote) {
        validateDates();
        state.approve(this, staffNote);
    }

    public void reject(String staffNote) {
        validateDates();
        state.reject(this, staffNote);
    }

    private void validateDates() {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Dates cannot be null.");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }
    }
}
