package org.example.lab3.domain.state;

public class FlatState implements PositionState {
    public static final FlatState INSTANCE = new FlatState();

    private FlatState() {}

    @Override public int position() { return 0; }

    @Override
    public PositionState next(double z, double entryZ, double exitZ, double stopZ) {
        if (z > entryZ) return ShortState.INSTANCE;
        if (z < -entryZ) return LongState.INSTANCE;
        return this;
    }
}
