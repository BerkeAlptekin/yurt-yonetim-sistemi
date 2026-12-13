
package com.yurt.pattern.state;

import com.yurt.model.LeaveRequest;

public class PendingState implements LeaveRequestState {

    @Override
    public void approve(LeaveRequest request, String staffNote) {
        request.setState(new ApprovedState());
        request.setStaffNote(staffNote);
    }

    @Override
    public void reject(LeaveRequest request, String staffNote) {
        request.setState(new RejectedState());
        request.setStaffNote(staffNote);
    }

    @Override
    public String getStatus() {
        return "BEKLEMEDE";
    }
}
