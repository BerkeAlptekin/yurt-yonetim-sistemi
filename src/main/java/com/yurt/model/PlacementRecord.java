package com.yurt.model;

/**
 * Öğrenci-oda yerleştirme kaydını (placements tablosu) temsil eden model sınıfı.
 */
public class PlacementRecord {

    private final int id;
    private final int studentId;
    private final String studentNo;
    private final String studentName;
    private final String department;
    private final AbstractRoom room;
    private final Integer assignedByStaffId;
    private final String startDate;
    private final String endDate;
    private final boolean active;
    private final String notes;

    public PlacementRecord(
            int id,
            int studentId,
            String studentNo,
            String studentName,
            String department,
            AbstractRoom room,
            Integer assignedByStaffId,
            String startDate,
            String endDate,
            boolean active,
            String notes
    ) {
        this.id = id;
        this.studentId = studentId;
        this.studentNo = studentNo;
        this.studentName = studentName;
        this.department = department;
        this.room = room;
        this.assignedByStaffId = assignedByStaffId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getDepartment() {
        return department;
    }

    public AbstractRoom getRoom() {
        return room;
    }

    public Integer getAssignedByStaffId() {
        return assignedByStaffId;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public boolean isActive() {
        return active;
    }

    public String getNotes() {
        return notes;
    }
}
