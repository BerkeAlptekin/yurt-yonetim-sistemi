
package com.yurt.pattern.state;

import com.yurt.model.LeaveRequest;

public class RejectedState implements LeaveRequestState {

    @Override
    public void approve(LeaveRequest request, String staffNote) {
        throw new IllegalStateException(
                "Rejected request cannot be approved."
        );
    }

    @Override
    public void reject(LeaveRequest request, String staffNote) {
        throw new IllegalStateException(
                "Leave request is already rejected."
        );
    }

    @Override
    public String getStatus() {
        return "REDDEDILDI";
    }
}
