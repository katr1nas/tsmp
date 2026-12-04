package org.example.lab3.observer;

import org.example.lab3.domain.RunRecord;

public interface RunListener {
    void onRunFinished(RunRecord record);
}
