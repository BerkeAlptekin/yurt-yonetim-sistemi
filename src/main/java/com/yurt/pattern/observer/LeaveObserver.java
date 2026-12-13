
package com.yurt.pattern.observer;

import com.yurt.model.LeaveRequest;

public interface LeaveObserver {

    void update(LeaveRequest request);

}
