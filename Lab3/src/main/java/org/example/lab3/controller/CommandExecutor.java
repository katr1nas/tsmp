package org.example.lab3.controller;

import org.example.lab3.command.Command;

import java.util.ArrayDeque;
import java.util.Deque;

/** INVOKER: stores commands in a queue, runs them and keeps a history for undo. */
public class CommandExecutor {
    private final Deque<Command> queue = new ArrayDeque<>();
    private final Deque<Command> history = new ArrayDeque<>();

    public void addCommand(Command c) { queue.addLast(c); }

    public boolean execute() {
        Command c = queue.pollFirst();
        if (c == null) return false;
        System.out.println("  -> " + c.description());
        c.execute();                 // if it throws, it is NOT put into history
        history.push(c);
        return true;
    }

    public void executeAll() {
        while (!queue.isEmpty()) execute();
    }

    public boolean undoLast() {
        Command c = history.poll();
        if (c == null) return false;
        System.out.println("  <- undo: " + c.description());
        c.undo();
        return true;
    }

    public int pending() { return queue.size(); }

    public int historySize() { return history.size(); }
}
