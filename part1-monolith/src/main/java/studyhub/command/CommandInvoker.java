package studyhub.command;

import java.util.ArrayDeque;
import java.util.Deque;

public class CommandInvoker {

    private final Deque<Command> history = new ArrayDeque<>();

    public void execute(Command command) {
        System.out.println("[Command] Execute: " + command.description());
        command.execute();
        history.push(command);
    }

    public boolean undo() {
        if (history.isEmpty()) {
            System.out.println("[Command] Nothing to undo");
            return false;
        }
        Command last = history.pop();
        System.out.println("[Command] Undo: " + last.description());
        last.undo();
        return true;
    }

    public int historySize() {
        return history.size();
    }

    public void clear() {
        history.clear();
    }
}
