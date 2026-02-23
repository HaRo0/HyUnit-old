package net.haro0.hytale.hyunit.tests.context;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class TickContext {
    private final int tickNumber;
    private final float tickDelta;
    private int doneTicks = 0;

    public void markTicked() {
        doneTicks++;
    }

    public boolean isComplete() {
        return doneTicks >= tickNumber;
    }

}
