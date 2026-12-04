package org.example.lab3.command;

/** COMMAND interface: every request becomes an object that can be executed and undone. */
public interface Command {
    String description();

    void execute();

    void undo();
}
