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

    private static final String FRANCHISE_ID = "6745f1c2e4b0a1b2c3d4e5f6";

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

    @Test
    void shouldRenameFranchiseWithTheTrimmedName() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(franchiseRepository.existsByNameAndIdNot("Burger Town Premium", FRANCHISE_ID)).thenReturn(Mono.just(false));
        when(franchiseRepository.update(any(Franchise.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "  Burger Town Premium  "))
                .expectNext(Franchise.builder().id(FRANCHISE_ID).name("Burger Town Premium").build())
                .verifyComplete();
    }

    @Test
    void shouldNotRenameFranchiseThatDoesNotExist() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "Burger Town Premium"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verify(franchiseRepository, never()).existsByNameAndIdNot(any(), any());
        verify(franchiseRepository, never()).update(any());
    }

    @Test
    void shouldNotRenameFranchiseToTheNameOfAnotherFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(franchiseRepository.existsByNameAndIdNot("Pizza Land", FRANCHISE_ID)).thenReturn(Mono.just(true));

        StepVerifier.create(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "Pizza Land"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_ALREADY_EXISTS))
                .verify();

        verify(franchiseRepository, never()).update(any());
    }

    @Test
    void shouldPropagateDuplicateDetectedWhileRenaming() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(franchiseRepository.existsByNameAndIdNot("Pizza Land", FRANCHISE_ID)).thenReturn(Mono.just(false));
        when(franchiseRepository.update(any(Franchise.class)))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.FRANCHISE_ALREADY_EXISTS)));

        StepVerifier.create(franchiseUseCase.updateFranchiseName(FRANCHISE_ID, "Pizza Land"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_ALREADY_EXISTS))
                .verify();
    }

    private static boolean isBusinessError(Throwable error, BusinessErrorCode code) {
        return error instanceof BusinessException business && business.getErrorCode() == code;
    }
}
