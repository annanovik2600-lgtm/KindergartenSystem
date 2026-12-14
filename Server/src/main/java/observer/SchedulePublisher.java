package observer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SchedulePublisher implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private Connection connection;

    public SchedulePublisher(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void attach(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(int groupId) {
        for (Observer observer : observers) {
            observer.update(groupId);
        }
    }

    public void publishSchedule(int groupId) throws SQLException {
        notifyObservers(groupId);
    }
}