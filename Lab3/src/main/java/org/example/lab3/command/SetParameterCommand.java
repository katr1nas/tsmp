package org.example.lab3.command;

import org.example.lab3.domain.ExperimentSession;

public class SetParameterCommand implements Command {
    private final ExperimentSession session;
    private final String key;
    private final double value;
    private Double previous;

    public SetParameterCommand(ExperimentSession session, String key, double value) {
        this.session = session; this.key = key; this.value = value;
    }

    @Override public String description() { return "set " + key + " = " + value; }

    @Override
    public void execute() {
        Double old = session.getParameter(key);
        session.setParameter(key, value);   // may throw; previous is saved only after success
        previous = old;
    }

    @Override
    public void undo() { session.unsetParameter(key, previous); }
}
