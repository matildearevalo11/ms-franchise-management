package co.com.nequi.config;

import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.model.product.gateways.ProductRepository;
import co.com.nequi.model.store.gateways.StoreRepository;
import co.com.nequi.usecase.franchise.FranchiseUseCase;
import co.com.nequi.usecase.product.ProductUseCase;
import co.com.nequi.usecase.store.StoreUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class UseCasesConfigTest {

    @Test
    void shouldRegisterUseCasesWithTheirGateways() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.registerBean(FranchiseRepository.class, () -> mock(FranchiseRepository.class));
        context.registerBean(StoreRepository.class, () -> mock(StoreRepository.class));
        context.registerBean(ProductRepository.class, () -> mock(ProductRepository.class));
        context.register(UseCasesConfig.class);
        context.refresh();

        assertThat(context.getBean(FranchiseUseCase.class)).isNotNull();
        assertThat(context.getBean(StoreUseCase.class)).isNotNull();
        assertThat(context.getBean(ProductUseCase.class)).isNotNull();

        context.close();
    }
}
