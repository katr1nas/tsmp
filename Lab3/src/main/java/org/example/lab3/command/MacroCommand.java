package org.example.lab3.command;

import java.util.ArrayList;
import java.util.List;

/** Several commands executed as one; if one fails, the already executed ones are rolled back. */
public class MacroCommand implements Command {
    private final String name;
    private final List<Command> steps;

    public MacroCommand(String name, List<Command> steps) {
        this.name = name; this.steps = List.copyOf(steps);
    }

    @Override public String description() { return "macro '" + name + "' (" + steps.size() + " steps)"; }

    @Override
    public void execute() {
        List<Command> done = new ArrayList<>();
        try {
            for (Command c : steps) { c.execute(); done.add(c); }
        } catch (RuntimeException e) {
            for (int i = done.size() - 1; i >= 0; i--) done.get(i).undo();
            throw e;
        }
    }

    @Override
    public void undo() {
        for (int i = steps.size() - 1; i >= 0; i--) steps.get(i).undo();
    }
}
