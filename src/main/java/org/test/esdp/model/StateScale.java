package org.test.esdp.model;

public final class StateScale {

    public static final int MIN = 1;
    public static final int MAX = 10;
    public static final int MIDDLE = (MIN + MAX) / 2;

    private StateScale() {
    }

    public static double invert(double value) {
        return MIN + MAX - value;
    }
}
