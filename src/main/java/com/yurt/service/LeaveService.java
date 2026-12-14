package com.yurt.service;

import com.yurt.dao.LeaveDAO;
import com.yurt.model.LeaveRequest;
import com.yurt.model.Ogrenci;
import com.yurt.model.YurtPersoneli;
import com.yurt.pattern.observer.NotificationManager;
import com.yurt.pattern.observer.StudentLeaveObserver;
import com.yurt.pattern.observer.StaffLeaveObserver;
import com.yurt.model.ScreenType;
import com.yurt.contract.LeaveHistoryProvider;
import com.yurt.contract.LeaveHistoryRecord;
import com.yurt.pattern.observer.DatabaseNotificationObserver;
import com.yurt.model.NotificationRecord;

import java.time.LocalDate;
import java.util.List;

public class LeaveService implements LeaveHistoryProvider {

    private final LeaveDAO leaveDAO;
    private final AuthService authService;
    private final NotificationManager notificationManager;

    public LeaveService() {
        this.leaveDAO = new LeaveDAO();
        this.authService = new AuthService();
        this.notificationManager = new NotificationManager();

        this.notificationManager.addObserver(
                new StudentLeaveObserver()
        );

        this.notificationManager.addObserver(
                new StaffLeaveObserver()
        );

        this.notificationManager.addObserver(
                new DatabaseNotificationObserver()
        );
    }

    public boolean submitLeaveRequest(
            LocalDate startDate,
            LocalDate endDate,
            String reason
    ) {
        Ogrenci student = authService.requireStudent();

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Dates cannot be null.");
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Leave reason cannot be empty."
            );
        }

        LeaveRequest request = new LeaveRequest(
                0,
                student.getOgrenciId(),
                startDate,
                endDate,
                reason.trim()
        );

        return leaveDAO.addLeaveRequest(request);
    }

    public List<LeaveRequest> getMyLeaveHistory() {
        Ogrenci student = authService.requireStudent();
        authService.requireScreenAccess(ScreenType.OGRENCI_IZIN_OLUSTUR);

        authService.requireScreenAccess(
                ScreenType.OGRENCI_IZIN_GECMISI
        );

        return leaveDAO.getLeaveRequestsByStudentId(
                student.getOgrenciId()
        );
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        authService.requireStaff();

        authService.requireScreenAccess(
                ScreenType.PERSONEL_IZIN_ONAY
        );

        return leaveDAO.getAllLeaveRequests();
    }

    public boolean updateLeaveRequest(LeaveRequest request) {
        Ogrenci student = authService.requireStudent();

        if (request.getStudentId() != student.getOgrenciId()) {
            throw new SecurityException(
                    "You can only update your own leave requests."
            );
        }

        return leaveDAO.updateLeaveRequest(request);
    }

    public boolean deleteLeaveRequest(int requestId) {
        Ogrenci student = authService.requireStudent();

        List<LeaveRequest> requests =
                leaveDAO.getLeaveRequestsByStudentId(
                        student.getOgrenciId()
                );

        boolean belongsToStudent = requests.stream()
                .anyMatch(request -> request.getId() == requestId);

        if (!belongsToStudent) {
            throw new SecurityException(
                    "You can only delete your own leave requests."
            );
        }

        return leaveDAO.deleteLeaveRequest(requestId);
    }

    public boolean approveLeaveRequest(int requestId, String staffNote) {
        YurtPersoneli staff = authService.requireStaff();

        authService.requireScreenAccess(
                ScreenType.PERSONEL_IZIN_ONAY
        );

        List<LeaveRequest> requests = leaveDAO.getAllLeaveRequests();

        LeaveRequest request = requests.stream()
                .filter(item -> item.getId() == requestId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Leave request not found."
                ));

        request.approve(staffNote);

        boolean success = leaveDAO.updateLeaveStatus(
                requestId,
                request.getStatus(),
                staffNote,
                staff.getPersonelId()
        );

        if (success) {
            notificationManager.notifyObservers(request);
        }

        return success;
    }

    public boolean rejectLeaveRequest(int requestId, String staffNote) {
        YurtPersoneli staff = authService.requireStaff();

        authService.requireScreenAccess(
                ScreenType.PERSONEL_IZIN_ONAY
        );

        List<LeaveRequest> requests = leaveDAO.getAllLeaveRequests();

        LeaveRequest request = requests.stream()
                .filter(item -> item.getId() == requestId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Leave request not found."
                ));

        request.reject(staffNote);

        boolean success = leaveDAO.updateLeaveStatus(
                requestId,
                request.getStatus(),
                staffNote,
                staff.getPersonelId()
        );

        if (success) {
            notificationManager.notifyObservers(request);
        }

        return success;
    }

    public List<LeaveRequest> getLeaveReport(
            LocalDate startDate,
            LocalDate endDate
    ) {
        authService.requireStaff();

        authService.requireScreenAccess(
                ScreenType.PERSONEL_IZIN_RAPOR
        );

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Report dates cannot be null."
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date."
            );
        }

        return leaveDAO.getLeaveRequestsByDateRange(
                startDate,
                endDate
        );
    }

    @Override
    public List<LeaveHistoryRecord> getLeaveHistoryByStudentId(
            int studentId
    ) {
        authService.requireStudentSelfOrStaff(studentId);

        return leaveDAO.getLeaveHistoryRecordsByStudentId(studentId);
    }


    public List<NotificationRecord> getMyNotifications() {

        Ogrenci student = authService.requireStudent();

        authService.requireScreenAccess(
                ScreenType.OGRENCI_IZIN_GECMISI
        );

        return leaveDAO.getNotificationsByUserId(student.getId());
    }

    public boolean markMyNotificationAsRead(int notificationId) {

        Ogrenci student = authService.requireStudent();

        authService.requireScreenAccess(
                ScreenType.OGRENCI_IZIN_GECMISI
        );

        return leaveDAO.markNotificationAsRead(
                notificationId,
                student.getId()
        );
    }

}