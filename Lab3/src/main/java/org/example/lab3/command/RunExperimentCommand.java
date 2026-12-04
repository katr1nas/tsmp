package org.example.lab3.command;

import org.example.lab3.domain.ExperimentSession;
import org.example.lab3.domain.RunRecord;

public class RunExperimentCommand implements Command {
    private final ExperimentSession session;
    private final String label;
    private RunRecord record;

    public RunExperimentCommand(ExperimentSession session, String label) {
        this.session = session; this.label = label;
    }

    @Override public String description() { return "run experiment '" + label + "'"; }

    @Override public void execute() { record = session.run(label); }

    @Override public void undo() { if (record != null) session.removeRun(record); }
}
