
package com.yurt.pattern.state;

import com.yurt.model.LeaveRequest;

public interface LeaveRequestState {

    void approve(LeaveRequest request, String staffNote);

    void reject(LeaveRequest request, String staffNote);

    String getStatus();
}
