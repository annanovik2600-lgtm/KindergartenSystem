package strategy;

import models.ScheduleEntry;

public interface ScheduleStrategy {
    boolean check(ScheduleEntry newEntry, java.util.List<ScheduleEntry> existingEntries) throws Exception;
}