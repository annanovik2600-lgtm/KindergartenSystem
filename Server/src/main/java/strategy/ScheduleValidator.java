package strategy;

import models.ScheduleEntry;
import java.util.ArrayList;
import java.util.List;

public class ScheduleValidator {
    private List<ScheduleStrategy> strategies = new ArrayList<>();

    public void addStrategy(ScheduleStrategy strategy) {
        strategies.add(strategy);
    }

    public void validate(ScheduleEntry newEntry, List<ScheduleEntry> existingEntries) throws Exception {
        for (ScheduleStrategy strategy : strategies) {
            strategy.check(newEntry, existingEntries);
        }
    }
}