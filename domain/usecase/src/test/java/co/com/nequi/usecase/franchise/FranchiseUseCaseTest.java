package co.com.nequi.usecase.franchise;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.Franchise;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FranchiseUseCaseTest {

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private FranchiseUseCase franchiseUseCase;

    @Test
    void shouldCreateFranchiseLeavingTheIdToTheRepository() {
        when(franchiseRepository.existsByName("Burger Town")).thenReturn(Mono.just(false));
        when(franchiseRepository.create(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(franchiseUseCase.createFranchise("Burger Town"))
                .assertNext(franchise -> {
                    assertThat(franchise.getId()).isNull();
                    assertThat(franchise.getName()).isEqualTo("Burger Town");
                })
                .verifyComplete();
    }

    @Test
    void shouldTrimNameBeforeCheckingAndCreating() {
        when(franchiseRepository.existsByName("Burger Town")).thenReturn(Mono.just(false));
        when(franchiseRepository.create(any(Franchise.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(franchiseUseCase.createFranchise("  Burger Town  "))
                .expectNextCount(1)
                .verifyComplete();

        ArgumentCaptor<Franchise> created = ArgumentCaptor.forClass(Franchise.class);
        verify(franchiseRepository).create(created.capture());
        assertThat(created.getValue().getName()).isEqualTo("Burger Town");
    }

    @Test
    void shouldNotCreateFranchiseWhenNameAlreadyExists() {
        when(franchiseRepository.existsByName("Burger Town")).thenReturn(Mono.just(true));

        StepVerifier.create(franchiseUseCase.createFranchise("Burger Town"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_ALREADY_EXISTS))
                .verify();

        verify(franchiseRepository, never()).create(any());
    }

    @Test
    void shouldPropagateDuplicateDetectedWhileCreating() {
        when(franchiseRepository.existsByName("Burger Town")).thenReturn(Mono.just(false));
        when(franchiseRepository.create(any(Franchise.class)))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)));

        StepVerifier.create(franchiseUseCase.createFranchise("Burger Town"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_ALREADY_EXISTS))
                .verify();
    }

    private static boolean isBusinessError(Throwable error, BusinessErrorCode code) {
        return error instanceof BusinessException business && business.getErrorCode() == code;
    }
}
