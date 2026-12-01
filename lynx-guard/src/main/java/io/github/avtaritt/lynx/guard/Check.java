package io.github.avtaritt.lynx.guard;

public record Check(String method, String target, String expected, Strength strength, int line, String note) {

    public Check {
        target = target == null ? "" : target;
        expected = expected == null ? "" : expected;
        note = note == null ? "" : note;
    }

    public boolean canFail() {
        return strength != Strength.CANNOT_FAIL;
    }
}
