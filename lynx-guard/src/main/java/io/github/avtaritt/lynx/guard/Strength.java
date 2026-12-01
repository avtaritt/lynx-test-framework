package io.github.avtaritt.lynx.guard;

public enum Strength {
    CANNOT_FAIL(0, "cannot fail"),
    PRESENCE(1, "presence"),
    PARTIAL(2, "partial or shape"),
    EXACT(3, "exact value"),
    WHOLE(4, "whole object");

    private final int score;
    private final String label;

    Strength(int score, String label) {
        this.score = score;
        this.label = label;
    }

    public int score() {
        return score;
    }

    public String label() {
        return label;
    }

    public boolean weakerThan(Strength other) {
        return score < other.score;
    }
}
