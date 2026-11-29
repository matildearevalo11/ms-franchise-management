package co.com.nequi.mongo.resilience;

import java.time.Duration;

public final class MongoResilienceFixture {

    public static final Duration TIMEOUT = Duration.ofMillis(200);
    public static final int MAX_ATTEMPTS = 3;
    public static final int MINIMUM_NUMBER_OF_CALLS = 4;

    private MongoResilienceFixture() {
    }

    public static MongoResilience mongoResilience() {
        ResilienceProperties properties = new ResilienceProperties(
                TIMEOUT,
                new ResilienceProperties.Retry(MAX_ATTEMPTS, Duration.ofMillis(10), 2.0),
                new ResilienceProperties.CircuitBreaker(
                        MINIMUM_NUMBER_OF_CALLS, MINIMUM_NUMBER_OF_CALLS, 50, Duration.ofMinutes(1), 1));
        ResilienceConfig config = new ResilienceConfig();
        return new MongoResilience(
                config.mongoTimeLimiter(properties),
                config.mongoCircuitBreaker(properties),
                config.mongoRetry(properties));
    }
}
