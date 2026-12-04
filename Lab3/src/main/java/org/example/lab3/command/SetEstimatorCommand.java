package org.example.lab3.command;

import org.example.lab3.domain.ExperimentSession;

public class SetEstimatorCommand implements Command {
    private final ExperimentSession session;
    private final String name;
    private String previous;

    public SetEstimatorCommand(ExperimentSession session, String name) {
        this.session = session; this.name = name;
    }

    @Override public String description() { return "use estimator " + name; }

    @Override
    public void execute() {
        String old = session.getEstimator();
        session.setEstimator(name);
        previous = old;
    }

    @Override
    public void undo() { session.setEstimator(previous); }
}
