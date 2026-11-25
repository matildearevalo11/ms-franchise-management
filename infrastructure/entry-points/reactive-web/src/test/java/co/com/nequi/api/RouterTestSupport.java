package co.com.nequi.api;

import co.com.nequi.api.config.CorsConfig;
import co.com.nequi.api.config.OpenApiConfig;
import co.com.nequi.api.config.SecurityHeadersFilter;
import co.com.nequi.api.error.ApiErrorHandler;
import co.com.nequi.api.franchise.FranchiseHandler;
import co.com.nequi.api.franchise.FranchiseRouter;
import co.com.nequi.api.validation.RequestValidator;
import co.com.nequi.usecase.franchise.FranchiseUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

@WebFluxTest
@ContextConfiguration(classes = {
        FranchiseRouter.class, FranchiseHandler.class, RequestValidator.class, ApiErrorHandler.class,
        CorsConfig.class, SecurityHeadersFilter.class, OpenApiConfig.class, RouterTestSupport.FixedClockConfig.class
})
@TestPropertySource(properties = "cors.allowed-origins=http://localhost:4200")
public abstract class RouterTestSupport {

    protected static final String FRANCHISE_ID = "7b2e1c3a-9d4f-4b8e-a1c2-5f6e7d8c9b0a";
    protected static final String FIXED_TIMESTAMP = "2026-11-25T15:30:00Z";

    @Autowired
    protected WebTestClient webTestClient;

    @MockitoBean
    protected FranchiseUseCase franchiseUseCase;

    @Configuration
    static class FixedClockConfig {

        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse(FIXED_TIMESTAMP), ZoneOffset.UTC);
        }
    }
}
