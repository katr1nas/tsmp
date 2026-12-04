package org.example.lab3.domain.state;

public interface PositionState {
    int position();

    PositionState next(double z, double entryZ, double exitZ, double stopZ);
}
