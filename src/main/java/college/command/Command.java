package college.command;

/** Command: an action that changes the data and knows how to cancel itself. */
public interface Command {
    /** Returns false if nothing changed, and then there is nothing to undo. */
    boolean execute();

    void undo();

    /** Short text for the observers. */
    String getDescription();
}
