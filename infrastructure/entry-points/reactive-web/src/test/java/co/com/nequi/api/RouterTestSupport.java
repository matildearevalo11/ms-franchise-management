package co.com.nequi.api;

import co.com.nequi.api.config.CorsConfig;
import co.com.nequi.api.config.OpenApiConfig;
import co.com.nequi.api.config.SecurityHeadersFilter;
import co.com.nequi.api.error.ApiErrorHandler;
import co.com.nequi.api.franchise.FranchiseHandler;
import co.com.nequi.api.franchise.FranchiseRouter;
import co.com.nequi.api.product.ProductHandler;
import co.com.nequi.api.product.ProductRouter;
import co.com.nequi.api.store.StoreHandler;
import co.com.nequi.api.store.StoreRouter;
import co.com.nequi.api.validation.RequestValidator;
import co.com.nequi.usecase.franchise.FranchiseUseCase;
import co.com.nequi.usecase.product.ProductUseCase;
import co.com.nequi.usecase.store.StoreUseCase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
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
@AutoConfigureWebTestClient(timeout = "30s")
@ContextConfiguration(classes = {
        FranchiseRouter.class, FranchiseHandler.class, StoreRouter.class, StoreHandler.class,
        ProductRouter.class, ProductHandler.class, RequestValidator.class, ApiErrorHandler.class,
        CorsConfig.class, SecurityHeadersFilter.class, OpenApiConfig.class, RouterTestSupport.FixedClockConfig.class
})
@TestPropertySource(properties = {
        "cors.allowed-origins=http://localhost:4200",
        "spring.jackson.deserialization.ACCEPT_FLOAT_AS_INT=false"
})
public abstract class RouterTestSupport {

    protected static final String FRANCHISE_ID = "6745f1c2e4b0a1b2c3d4e5f6";
    protected static final String STORE_ID = "6745f1c2e4b0a1b2c3d4e5f7";
    protected static final String PRODUCT_ID = "6745f1c2e4b0a1b2c3d4e5f8";
    protected static final String FIXED_TIMESTAMP = "2026-11-25T15:30:00Z";

    @Autowired
    protected WebTestClient webTestClient;

    @MockitoBean
    protected FranchiseUseCase franchiseUseCase;

    @MockitoBean
    protected StoreUseCase storeUseCase;

    @MockitoBean
    protected ProductUseCase productUseCase;

    @Configuration
    static class FixedClockConfig {

        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse(FIXED_TIMESTAMP), ZoneOffset.UTC);
        }
    }
}
