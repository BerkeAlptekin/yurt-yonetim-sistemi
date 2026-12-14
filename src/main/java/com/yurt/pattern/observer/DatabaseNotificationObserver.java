
package com.yurt.pattern.observer;

import com.yurt.config.DatabaseConnection;
import com.yurt.model.LeaveRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DatabaseNotificationObserver implements LeaveObserver {

    private final DatabaseConnection database =
            DatabaseConnection.getInstance();

    @Override
    public void update(LeaveRequest request) {

        String status = request.getStatus();

        String title;
        String message;

        if ("ONAYLANDI".equals(status)) {
            title = "İzin Talebi Onaylandı";
            message = "İzin talebiniz onaylandı. Tarih: "
                    + request.getStartDate()
                    + " - " + request.getEndDate();

        } else if ("REDDEDILDI".equals(status)) {
            title = "İzin Talebi Reddedildi";
            message = "İzin talebiniz reddedildi. Tarih: "
                    + request.getStartDate()
                    + " - " + request.getEndDate();

        } else {
            return;
        }

        String sql = """
                INSERT INTO notifications
                (user_id, leave_request_id, title, message)
                SELECT user_id, ?, ?, ?
                FROM students
                WHERE id = ?
                """;

        try {
            Connection connection = database.getConnection();

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, request.getId());
                statement.setString(2, title);
                statement.setString(3, message);
                statement.setInt(4, request.getStudentId());

                int result = statement.executeUpdate();

                if (result > 0) {
                    System.out.println(
                            "Database Notification: Saved successfully."
                    );
                } else {
                    System.out.println(
                            "Database Notification: Student not found."
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println(
                    "Database Notification Error: " + e.getMessage()
            );
        }
    }
}
