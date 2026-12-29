package college;

import college.command.Invoker;
import college.event.ActivityLog;
import college.event.EventPublisher;
import college.storage.FileStorage;
import college.storage.Storage;
import college.ui.ConsoleUI;

import java.util.Scanner;

/** Builds the parts and connects them. The only class that knows the concrete types. */
public class Main {
    private static final String DATA_FILE = "college_data.bin";

    public static void main(String[] args) {
        EventPublisher publisher = new EventPublisher();
        publisher.attach(ActivityLog.getInstance());

        Storage storage = new FileStorage(DATA_FILE);
        new ConsoleUI(new Scanner(System.in), storage, new Invoker(publisher)).run();
    }
}
