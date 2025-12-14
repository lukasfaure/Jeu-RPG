package eu.telecomnancy.rpg.patterns.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class GameInvoker {

    private final Deque<Command> queue = new ArrayDeque<>();
    private final List<Command> history = new ArrayList<>();

    public void add(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("command cannot be null");
        }
        queue.addLast(command);
    }

    public int queuedCount() {
        return queue.size();
    }

    public int historyCount() {
        return history.size();
    }

    public void executeAll() {
        while (!queue.isEmpty()) {
            Command c = queue.removeFirst();
            c.execute();
            history.add(c);
        }
    }

    public void undoLast() {
        if (history.isEmpty()) {
            return;
        }
        Command last = history.remove(history.size() - 1);
        last.undo();
    }

    public void clear() {
        queue.clear();
        history.clear();
    }
}