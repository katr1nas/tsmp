package org.example.lab3.domain.state;

public class ShortState implements PositionState {
    public static final ShortState INSTANCE = new ShortState();

    private ShortState() {}

    @Override public int position() { return -1; }

    @Override
    public PositionState next(double z, double entryZ, double exitZ, double stopZ) {
        if (Math.abs(z) < exitZ || Math.abs(z) > stopZ) return FlatState.INSTANCE;
        return this;
    }
}
