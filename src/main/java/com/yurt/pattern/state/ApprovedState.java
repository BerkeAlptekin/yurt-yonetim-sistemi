
package com.yurt.pattern.state;

import com.yurt.model.LeaveRequest;

public class ApprovedState implements LeaveRequestState {

    @Override
    public void approve(LeaveRequest request, String staffNote) {
        throw new IllegalStateException(
                "Leave request is already approved."
        );
    }

    @Override
    public void reject(LeaveRequest request, String staffNote) {
        throw new IllegalStateException(
                "Approved request cannot be rejected."
        );
    }

    @Override
    public String getStatus() {
        return "ONAYLANDI";
    }
}
