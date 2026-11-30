package clook;

/** Owner: Escaner, Alessandra Loraine */

public final class ClookStep {
    private final int from;
    private final int to;
    private final boolean serviced;
    private final boolean jump;

    ClookStep(int from, int to, boolean serviced, boolean jump) {
        this.from = from;
        this.to = to;
        this.serviced = serviced;
        this.jump = jump;
    }

    public int getFrom() {
        return from;
    }

    public int getTo() {
        return to;
    }

    public int getMovement() {
        return Math.abs(to - from);
    }

    public boolean isServiced() {
        return serviced;
    }

    public boolean isJump() {
        return jump;
    }
}
