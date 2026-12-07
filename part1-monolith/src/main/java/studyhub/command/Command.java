package studyhub.command;

/**
 * Command — encapsulate an undoable action.
 */
public interface Command {
    void execute();
    void undo();
    String description();
}
