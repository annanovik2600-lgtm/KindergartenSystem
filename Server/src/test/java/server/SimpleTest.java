package server;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SimpleTest {

    @Test
    public void testAlwaysPasses() {
        assertTrue(true);
        System.out.println("JUnit работает!");
    }
}