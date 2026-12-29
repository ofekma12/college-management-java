package college;

import college.command.Invoker;
import college.event.EventPublisher;
import college.model.College;
import college.storage.Storage;
import college.ui.ConsoleUI;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the real menu with typed input. */
class ConsoleUITest {
    private College saved;

    private String run(String... lines) {
        Storage storage = new Storage() {
            @Override
            public College load() {
                return null;
            }

            @Override
            public void save(College college) {
                saved = college;
            }
        };
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(output, true));
        try {
            Scanner input = new Scanner(String.join("\n", lines));
            new ConsoleUI(input, storage, new Invoker(new EventPublisher())).run();
        } finally {
            System.setOut(original);
        }
        return output.toString();
    }

    @Test
    void sortingKeepsLecturersWithTheSameSalary() {
        String output = run("Test",
                "1", "Dana", "1", "3", "CS", "10000",
                "1", "Yossi", "2", "3", "CS", "10000",
                "1", "Noa", "3", "1", "CS", "5000",
                "16", "2", "0");
        int noa = output.indexOf("Noa (");
        int dana = output.indexOf("Dana (");
        int yossi = output.indexOf("Yossi (");
        assertTrue(0 < noa && noa < dana && dana < yossi, output);
    }

    @Test
    void wrongInputIsAskedAgain() {
        String output = run("", "Test",
                "abc", "99", "-1", "99999999999",
                "1", "Dana", "x", "1", "9", "3", "CS", "-5", "100",
                "0");
        assertEquals(100, saved.findLecturer("Dana").getSalary());
        assertTrue(output.contains("Please enter a whole number between 0 and 23."));
        assertTrue(output.contains("Please enter a whole number between 1 and 4."));
    }

    @Test
    void closedInputStillSaves() {
        run("Test", "6", "Software", "10");
        assertNotNull(saved.findDepartment("Software"));
    }

    @Test
    void everyMenuOptionRuns() {
        String output = run("Test",
                "1", "Dana", "1", "3", "CS", "100",
                "1", "Rami", "2", "4", "CS", "200", "MIT",
                "2", "Board", "Dana", "4",
                "3", "Board", "Rami",
                "4", "Board", "Rami",
                "5", "Board", "Dana",
                "6", "Software", "10",
                "6", "Math", "5",
                "7", "11", "Software", "Dana", "8", "Software",
                "9", "10", "12", "Dana", "Paper",
                "13", "Dana", "Rami",
                "14", "Software", "Math", "2",
                "15", "Board",
                "16", "1", "17", "2", "18", "3",
                "19", "Engineering", "20", "Engineering", "Software",
                "21", "22", "23", "0");
        for (String expected : new String[]{"Average salary: 150.00", "Average salary: 100.00",
                "Dana has more articles.", "Software has more articles.", "Created \"new-Board\".",
                "chair=Rami  members=1", "+ Faculty \"Engineering\"", "The last action was cancelled.",
                "Data saved."}) {
            assertTrue(output.contains(expected), expected + " is missing from:\n" + output);
        }
    }
}
