package org.example.lab3.domain.state;

public class LongState implements PositionState {
    public static final LongState INSTANCE = new LongState();

    private LongState() {}

    @Override public int position() { return 1; }

    @Override
    public PositionState next(double z, double entryZ, double exitZ, double stopZ) {
        if (Math.abs(z) < exitZ || Math.abs(z) > stopZ) return FlatState.INSTANCE;
        return this;
    }
}
