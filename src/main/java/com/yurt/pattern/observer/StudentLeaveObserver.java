
package com.yurt.pattern.observer;

import com.yurt.model.LeaveRequest;

public class StudentLeaveObserver implements LeaveObserver {

    @Override
    public void update(LeaveRequest request) {
        System.out.println(
                "Student Notification: Your leave request status is now "
                        + request.getStatus()
        );
    }
}
