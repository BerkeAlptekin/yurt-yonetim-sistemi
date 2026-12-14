
package com.yurt.pattern.observer;

import com.yurt.model.LeaveRequest;

import java.util.ArrayList;
import java.util.List;

public class NotificationManager {

    private final List<LeaveObserver> observers = new ArrayList<>();

    public void addObserver(LeaveObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public void removeObserver(LeaveObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(LeaveRequest request) {
        for (LeaveObserver observer : observers) {
            observer.update(request);
        }
    }
}
