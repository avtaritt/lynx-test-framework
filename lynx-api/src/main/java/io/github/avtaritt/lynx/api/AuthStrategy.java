package io.github.avtaritt.lynx.api;

import io.restassured.specification.RequestSpecification;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Supplier;

@FunctionalInterface
public interface AuthStrategy {

    RequestSpecification apply(RequestSpecification request);

    static AuthStrategy none() {
        return request -> request;
    }

    static AuthStrategy basic(String username, String password) {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(password, "password");
        return request -> request.auth().preemptive().basic(username, password);
    }

    static AuthStrategy bearer(String token) {
        return bearer(() -> token);
    }

    static AuthStrategy bearer(Supplier<String> token) {
        Objects.requireNonNull(token, "token");
        return request -> request.header("Authorization", "Bearer " + token.get());
    }

    static AuthStrategy header(String name, Supplier<String> value) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(value, "value");
        return request -> request.header(name, value.get());
    }

    static AuthStrategy apiKey(String headerName, String key) {
        return header(headerName, () -> key);
    }

    static AuthStrategy apiKeyInQuery(String parameterName, String key) {
        Objects.requireNonNull(parameterName, "parameterName");
        return request -> request.queryParam(parameterName, key);
    }

    static AuthStrategy cookie(String name, Supplier<String> value) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(value, "value");
        return request -> request.cookie(name, value.get());
    }

    static TokenCache cacheToken(Supplier<String> fetchToken, Duration timeToLive) {
        return new TokenCache(fetchToken, timeToLive, Clock.systemUTC());
    }

    final class TokenCache implements Supplier<String> {

        private final Supplier<String> fetchToken;
        private final Duration timeToLive;
        private final Clock clock;
        private String token;
        private Instant expiresAt = Instant.EPOCH;

        TokenCache(Supplier<String> fetchToken, Duration timeToLive, Clock clock) {
            this.fetchToken = Objects.requireNonNull(fetchToken, "fetchToken");
            this.timeToLive = Objects.requireNonNull(timeToLive, "timeToLive");
            this.clock = Objects.requireNonNull(clock, "clock");
        }

        @Override
        public synchronized String get() {
            Instant now = clock.instant();
            if (token == null || !now.isBefore(expiresAt)) {
                String fresh = fetchToken.get();
                if (fresh == null || fresh.isBlank()) {
                    throw new IllegalStateException("Token fetcher returned no token");
                }
                token = fresh;
                expiresAt = now.plus(timeToLive);
            }
            return token;
        }

        public synchronized void clear() {
            token = null;
        }
    }
}
