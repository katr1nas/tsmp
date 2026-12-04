package org.example.lab3.command;

import org.example.lab3.domain.ExperimentSession;
import org.example.lab3.domain.RunRecord;

import java.util.List;

public class ClearResultsCommand implements Command {
    private final ExperimentSession session;
    private List<RunRecord> backup;

    public ClearResultsCommand(ExperimentSession session) { this.session = session; }

    @Override public String description() { return "clear all results"; }

    @Override
    public void execute() {
        backup = session.snapshotRuns();
        session.clearRuns();
    }

    @Override public void undo() { session.restoreRuns(backup); }
}
