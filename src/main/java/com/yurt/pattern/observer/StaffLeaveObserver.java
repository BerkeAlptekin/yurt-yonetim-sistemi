
package com.yurt.pattern.observer;

import com.yurt.model.LeaveRequest;

public class StaffLeaveObserver implements LeaveObserver {

    @Override
    public void update(LeaveRequest request) {
        System.out.println(
                "Staff Dashboard: Leave request status changed to "
                        + request.getStatus()
        );
    }
}
