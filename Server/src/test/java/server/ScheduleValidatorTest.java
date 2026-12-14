package server;

import org.junit.jupiter.api.Test;
import strategy.RoomConflictStrategy;
import strategy.TeacherConflictStrategy;
import strategy.ScheduleValidator;
import models.ScheduleEntry;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ScheduleValidatorTest {

    @Test
    public void testNoConflict() {
        ScheduleValidator validator = new ScheduleValidator();
        validator.addStrategy(new RoomConflictStrategy());
        validator.addStrategy(new TeacherConflictStrategy());

        ScheduleEntry newEntry = new ScheduleEntry(0, "Физкультура", 1, 101, 1, "09:00", 45);

        List<ScheduleEntry> existing = new ArrayList<>();
        existing.add(new ScheduleEntry(1, "Музыка", 2, 102, 1, "09:00", 45));

        assertDoesNotThrow(() -> validator.validate(newEntry, existing));
    }

    @Test
    public void testRoomConflict() {
        ScheduleValidator validator = new ScheduleValidator();
        validator.addStrategy(new RoomConflictStrategy());

        ScheduleEntry newEntry = new ScheduleEntry(0, "Физкультура", 1, 101, 1, "09:00", 45);
        List<ScheduleEntry> existing = new ArrayList<>();
        existing.add(new ScheduleEntry(1, "Музыка", 2, 101, 1, "09:00", 45));

        assertThrows(Exception.class, () -> validator.validate(newEntry, existing));
    }
}