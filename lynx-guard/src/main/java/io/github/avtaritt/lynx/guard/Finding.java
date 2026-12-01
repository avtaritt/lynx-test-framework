package io.github.avtaritt.lynx.guard;

public record Finding(Level level, String file, String unit, int line, String message) {

    public enum Level { FAIL, WARN, STRENGTHENED }
}
