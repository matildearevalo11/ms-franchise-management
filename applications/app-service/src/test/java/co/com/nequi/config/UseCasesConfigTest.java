package co.com.nequi.config;

import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.usecase.franchise.FranchiseUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class UseCasesConfigTest {

    @Test
    void shouldRegisterUseCasesWithTheirGateways() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.registerBean(FranchiseRepository.class, () -> mock(FranchiseRepository.class));
        context.register(UseCasesConfig.class);
        context.refresh();

        assertThat(context.getBean(FranchiseUseCase.class)).isNotNull();

        context.close();
    }
}
