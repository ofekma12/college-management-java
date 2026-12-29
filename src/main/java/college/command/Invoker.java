package college.command;

import college.event.EventPublisher;

import java.util.ArrayDeque;
import java.util.Deque;

/** Command: runs the commands, keeps them for undo and reports to the publisher. */
public class Invoker {
    private final Deque<Command> history = new ArrayDeque<>();
    private final EventPublisher publisher;

    public Invoker(EventPublisher publisher) {
        this.publisher = publisher;
    }

    /** Returns false if the command changed nothing. */
    public boolean run(Command command) {
        if (!command.execute()) {
            return false;
        }
        history.push(command);
        publisher.notifyObservers(command.getDescription());
        return true;
    }

    /** Cancels the last command. Returns false if there is none. */
    public boolean undo() {
        if (history.isEmpty()) {
            return false;
        }
        Command command = history.pop();
        command.undo();
        publisher.notifyObservers("Undo: " + command.getDescription());
        return true;
    }
}
