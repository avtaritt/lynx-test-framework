package io.github.avtaritt.lynx.api;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AuthStrategyTest {

    private final AtomicInteger fetches = new AtomicInteger();
    private final MovableClock clock = new MovableClock(Instant.parse("2026-01-01T10:00:00Z"));

    private AuthStrategy.TokenCache cache(Duration ttl) {
        return new AuthStrategy.TokenCache(() -> "token-" + fetches.incrementAndGet(), ttl, clock);
    }

    @Test
    void cachedTokenIsReusedUntilItExpires() {
        AuthStrategy.TokenCache token = cache(Duration.ofMinutes(10));

        assertThat(token.get()).isEqualTo("token-1");
        clock.advance(Duration.ofMinutes(9));
        assertThat(token.get()).isEqualTo("token-1");
        clock.advance(Duration.ofMinutes(1));
        assertThat(token.get()).isEqualTo("token-2");
        assertThat(fetches).hasValue(2);
    }

    @Test
    void clearForcesANewToken() {
        AuthStrategy.TokenCache token = cache(Duration.ofHours(1));
        token.get();

        token.clear();

        assertThat(token.get()).isEqualTo("token-2");
    }

    @Test
    void blankTokenIsRejected() {
        AuthStrategy.TokenCache token = new AuthStrategy.TokenCache(() -> " ", Duration.ofMinutes(1), clock);

        assertThatThrownBy(token::get)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Token fetcher returned no token");
    }

    private static final class MovableClock extends Clock {

        private Instant now;

        MovableClock(Instant start) {
            now = start;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
