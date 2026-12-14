package strategy;

import models.ScheduleEntry;
import java.util.List;

public class TeacherConflictStrategy implements ScheduleStrategy {
    @Override
    public boolean check(ScheduleEntry newEntry, List<ScheduleEntry> existingEntries) throws Exception {
        for (ScheduleEntry entry : existingEntries) {
            if (entry.getTeacherId() == newEntry.getTeacherId() &&
                    entry.getDayOfWeek() == newEntry.getDayOfWeek() &&
                    isTimeOverlap(entry.getStartTime(), entry.getDuration(),
                            newEntry.getStartTime(), newEntry.getDuration())) {
                throw new Exception("Учитель уже занят в это время");
            }
        }
        return true;
    }

    private boolean isTimeOverlap(String start1, int dur1, String start2, int dur2) {
        int start1Min = toMinutes(start1);
        int end1Min = start1Min + dur1;
        int start2Min = toMinutes(start2);
        int end2Min = start2Min + dur2;
        return (start1Min < end2Min && start2Min < end1Min);
    }

    private int toMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }
}