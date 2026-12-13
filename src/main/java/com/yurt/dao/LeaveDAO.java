
package com.yurt.dao;

import com.yurt.config.DatabaseConnection;
import com.yurt.model.LeaveRequest;

import com.yurt.pattern.state.ApprovedState;
import com.yurt.pattern.state.RejectedState;
import com.yurt.pattern.state.PendingState;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LeaveDAO {

    private final DatabaseConnection database =
            DatabaseConnection.getInstance();

    public boolean addLeaveRequest(LeaveRequest request) {

        String sql = """
                INSERT INTO leave_requests
                (student_id, start_date, end_date, reason)
                VALUES (?, ?, ?, ?)
                """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, request.getStudentId());
                statement.setString(2, request.getStartDate().toString());
                statement.setString(3, request.getEndDate().toString());
                statement.setString(4, request.getReason());

                int rows = statement.executeUpdate();

                if (rows > 0) {
                    try (Statement idStatement =
                                 connection.createStatement();
                         ResultSet rs = idStatement.executeQuery(
                                 "SELECT last_insert_rowid()")) {

                        if (rs.next()) {
                            request.setId(rs.getInt(1));
                        }
                    }

                    return true;
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save leave request.", e
            );
        }

        return false;
    }


    public List<LeaveRequest> getAllLeaveRequests() {

        List<LeaveRequest> requests = new ArrayList<>();

        String sql = """
            SELECT id, student_id, start_date, end_date,
                   reason, status, staff_note
            FROM leave_requests
            ORDER BY id DESC
            """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql);
                 ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    LeaveRequest request = new LeaveRequest(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            LocalDate.parse(rs.getString("start_date")),
                            LocalDate.parse(rs.getString("end_date")),
                            rs.getString("reason")
                    );

                    String status = rs.getString("status");

                    switch (status) {
                        case "ONAYLANDI" ->
                                request.setState(new ApprovedState());

                        case "REDDEDILDI" ->
                                request.setState(new RejectedState());

                        default ->
                                request.setState(new PendingState());
                    }

                    request.setStaffNote(rs.getString("staff_note"));

                    requests.add(request);
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve leave requests.", e
            );
        }

        return requests;
    }


    public List<LeaveRequest> getLeaveRequestsByStudentId(int studentId) {

        List<LeaveRequest> requests = new ArrayList<>();

        String sql = """
            SELECT id, student_id, start_date, end_date,
                   reason, status, staff_note
            FROM leave_requests
            WHERE student_id = ?
            ORDER BY id DESC
            """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, studentId);

                try (ResultSet rs = statement.executeQuery()) {

                    while (rs.next()) {

                        LeaveRequest request = new LeaveRequest(
                                rs.getInt("id"),
                                rs.getInt("student_id"),
                                LocalDate.parse(rs.getString("start_date")),
                                LocalDate.parse(rs.getString("end_date")),
                                rs.getString("reason")
                        );

                        String status = rs.getString("status");

                        switch (status) {
                            case "ONAYLANDI" ->
                                    request.setState(new ApprovedState());

                            case "REDDEDILDI" ->
                                    request.setState(new RejectedState());

                            default ->
                                    request.setState(new PendingState());
                        }

                        request.setStaffNote(rs.getString("staff_note"));

                        requests.add(request);
                    }
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve student leave history.", e
            );
        }

        return requests;
    }


    public boolean deleteLeaveRequest(int requestId) {

        String sql = """
            DELETE FROM leave_requests
            WHERE id = ? AND status = 'BEKLEMEDE'
            """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, requestId);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete leave request.", e
            );
        }
    }


    public boolean updateLeaveRequest(LeaveRequest request) {

        String sql = """
            UPDATE leave_requests
            SET start_date = ?,
                end_date = ?,
                reason = ?
            WHERE id = ?
              AND student_id = ?
              AND status = 'BEKLEMEDE'
            """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, request.getStartDate().toString());
                statement.setString(2, request.getEndDate().toString());
                statement.setString(3, request.getReason());
                statement.setInt(4, request.getId());
                statement.setInt(5, request.getStudentId());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to update leave request.", e
            );
        }
    }


    public boolean updateLeaveStatus(
            int requestId,
            String status,
            String staffNote,
            int staffId
    ) {

        if (!status.equals("ONAYLANDI")
                && !status.equals("REDDEDILDI")) {
            throw new IllegalArgumentException("Invalid leave status.");
        }

        String sql = """
            UPDATE leave_requests
            SET status = ?,
                staff_note = ?,
                decided_by_staff_id = ?,
                decided_at = datetime('now')
            WHERE id = ?
              AND status = 'BEKLEMEDE'
            """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, status);
                statement.setString(2, staffNote);
                statement.setInt(3, staffId);
                statement.setInt(4, requestId);

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to update leave status.", e
            );
        }
    }


    public List<LeaveRequest> getLeaveRequestsByDateRange(
            LocalDate startDate,
            LocalDate endDate
    ) {

        if (startDate == null || endDate == null
                || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Invalid date range.");
        }

        List<LeaveRequest> requests = new ArrayList<>();

        String sql = """
            SELECT id, student_id, start_date, end_date,
                   reason, status, staff_note
            FROM leave_requests
            WHERE start_date <= ?
              AND end_date >= ?
            ORDER BY start_date ASC
            """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setString(1, endDate.toString());
                statement.setString(2, startDate.toString());

                try (ResultSet rs = statement.executeQuery()) {

                    while (rs.next()) {
                        LeaveRequest request = new LeaveRequest(
                                rs.getInt("id"),
                                rs.getInt("student_id"),
                                LocalDate.parse(rs.getString("start_date")),
                                LocalDate.parse(rs.getString("end_date")),
                                rs.getString("reason")
                        );

                        String status = rs.getString("status");

                        switch (status) {
                            case "ONAYLANDI" ->
                                    request.setState(new ApprovedState());
                            case "REDDEDILDI" ->
                                    request.setState(new RejectedState());
                            default ->
                                    request.setState(new PendingState());
                        }

                        request.setStaffNote(rs.getString("staff_note"));
                        requests.add(request);
                    }
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to generate leave report.", e
            );
        }

        return requests;
    }


}
