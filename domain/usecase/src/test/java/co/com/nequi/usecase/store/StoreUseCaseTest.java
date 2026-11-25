package co.com.nequi.usecase.store;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.model.store.gateways.StoreRepository;
import co.com.nequi.model.store.Store;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreUseCaseTest {

    private static final String FRANCHISE_ID = "7b2e1c3a-9d4f-4b8e-a1c2-5f6e7d8c9b0a";

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private StoreUseCase storeUseCase;

    @Test
    void shouldAddStoreToExistingFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByNameAndFranchiseId("Downtown", FRANCHISE_ID)).thenReturn(Mono.just(false));
        when(storeRepository.create(any(Store.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(storeUseCase.addStore(FRANCHISE_ID, "Downtown"))
                .assertNext(store -> {
                    assertThat(store.getId()).isNotBlank();
                    assertThat(store.getName()).isEqualTo("Downtown");
                    assertThat(store.getFranchiseId()).isEqualTo(FRANCHISE_ID);
                })
                .verifyComplete();
    }

    @Test
    void shouldTrimNameBeforeCheckingAndCreating() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByNameAndFranchiseId("Downtown", FRANCHISE_ID)).thenReturn(Mono.just(false));
        when(storeRepository.create(any(Store.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(storeUseCase.addStore(FRANCHISE_ID, "  Downtown  "))
                .expectNextCount(1)
                .verifyComplete();

        ArgumentCaptor<Store> created = ArgumentCaptor.forClass(Store.class);
        verify(storeRepository).create(created.capture());
        assertThat(created.getValue().getName()).isEqualTo("Downtown");
    }

    @Test
    void shouldNotAddStoreToMissingFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(storeUseCase.addStore(FRANCHISE_ID, "Downtown"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(storeRepository);
    }

    @Test
    void shouldNotAddStoreWithDuplicatedNameInTheSameFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByNameAndFranchiseId("Downtown", FRANCHISE_ID)).thenReturn(Mono.just(true));

        StepVerifier.create(storeUseCase.addStore(FRANCHISE_ID, "Downtown"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_ALREADY_EXISTS))
                .verify();

        verify(storeRepository, never()).create(any());
    }

    @Test
    void shouldPropagateDuplicateDetectedWhileCreating() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByNameAndFranchiseId("Downtown", FRANCHISE_ID)).thenReturn(Mono.just(false));
        when(storeRepository.create(any(Store.class)))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.STORE_ALREADY_EXISTS)));

        StepVerifier.create(storeUseCase.addStore(FRANCHISE_ID, "Downtown"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_ALREADY_EXISTS))
                .verify();
    }

    private static boolean isBusinessError(Throwable error, BusinessErrorCode code) {
        return error instanceof BusinessException business && business.getErrorCode() == code;
    }
}
