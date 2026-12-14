package models;

import java.io.Serializable;

public class ScheduleEntry implements Serializable {
    private int id;
    private String activityName;
    private int teacherId;
    private int roomId;
    private int dayOfWeek;
    private String startTime;
    private int duration;

    public ScheduleEntry() {}

    public ScheduleEntry(int id, String activityName, int teacherId, int roomId,
                         int dayOfWeek, String startTime, int duration) {
        this.id = id;
        this.activityName = activityName;
        this.teacherId = teacherId;
        this.roomId = roomId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.duration = duration;
    }

    public void setActivityName(String activityName) { this.activityName = activityName; }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public int getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(int dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    @Override
    public String toString() {
        return activityName + " (" + startTime + ", " + duration + "мин)";
    }
}