package co.com.nequi.usecase.store;

import co.com.nequi.model.exception.BusinessErrorCode;
import co.com.nequi.model.exception.BusinessException;
import co.com.nequi.model.franchise.gateways.FranchiseRepository;
import co.com.nequi.model.store.Store;
import co.com.nequi.model.store.gateways.StoreRepository;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreUseCaseTest {

    private static final String FRANCHISE_ID = "6745f1c2e4b0a1b2c3d4e5f6";
    private static final String STORE_ID = "6745f1c2e4b0a1b2c3d4e5f7";

    @Mock
    private StoreRepository storeRepository;

    @Mock
    private FranchiseRepository franchiseRepository;

    @InjectMocks
    private StoreUseCase storeUseCase;

    @Test
    void shouldAddStoreLeavingTheIdToTheRepository() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByNameAndFranchiseId("Downtown", FRANCHISE_ID)).thenReturn(Mono.just(false));
        when(storeRepository.create(any(Store.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(storeUseCase.addStore(FRANCHISE_ID, "Downtown"))
                .assertNext(store -> {
                    assertThat(store.getId()).isNull();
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

    @Test
    void shouldRenameStoreWithTheTrimmedName() {
        givenStoreOfTheFranchise();
        when(storeRepository.existsByNameAndFranchiseIdAndIdNot("Historic Downtown", FRANCHISE_ID, STORE_ID))
                .thenReturn(Mono.just(false));
        when(storeRepository.update(any(Store.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "  Historic Downtown  "))
                .expectNext(Store.builder().id(STORE_ID).name("Historic Downtown").franchiseId(FRANCHISE_ID).build())
                .verifyComplete();
    }

    @Test
    void shouldNotRenameStoreOfMissingFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "Historic Downtown"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.FRANCHISE_NOT_FOUND))
                .verify();

        verifyNoInteractions(storeRepository);
    }

    @Test
    void shouldNotRenameStoreThatDoesNotBelongToTheFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByIdAndFranchiseId(STORE_ID, FRANCHISE_ID)).thenReturn(Mono.just(false));

        StepVerifier.create(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "Historic Downtown"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_NOT_FOUND))
                .verify();

        verify(storeRepository, never()).existsByNameAndFranchiseIdAndIdNot(any(), any(), any());
        verify(storeRepository, never()).update(any());
    }

    @Test
    void shouldNotRenameStoreToTheNameOfAnotherStoreOfTheFranchise() {
        givenStoreOfTheFranchise();
        when(storeRepository.existsByNameAndFranchiseIdAndIdNot("Uptown", FRANCHISE_ID, STORE_ID)).thenReturn(Mono.just(true));

        StepVerifier.create(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "Uptown"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_ALREADY_EXISTS))
                .verify();

        verify(storeRepository, never()).update(any());
    }

    @Test
    void shouldPropagateDuplicateDetectedWhileRenaming() {
        givenStoreOfTheFranchise();
        when(storeRepository.existsByNameAndFranchiseIdAndIdNot("Uptown", FRANCHISE_ID, STORE_ID)).thenReturn(Mono.just(false));
        when(storeRepository.update(any(Store.class)))
                .thenReturn(Mono.error(new BusinessException(BusinessErrorCode.STORE_ALREADY_EXISTS)));

        StepVerifier.create(storeUseCase.updateStoreName(FRANCHISE_ID, STORE_ID, "Uptown"))
                .expectErrorMatches(error -> isBusinessError(error, BusinessErrorCode.STORE_ALREADY_EXISTS))
                .verify();
    }

    private void givenStoreOfTheFranchise() {
        when(franchiseRepository.existsById(FRANCHISE_ID)).thenReturn(Mono.just(true));
        when(storeRepository.existsByIdAndFranchiseId(STORE_ID, FRANCHISE_ID)).thenReturn(Mono.just(true));
    }

    private static boolean isBusinessError(Throwable error, BusinessErrorCode code) {
        return error instanceof BusinessException business && business.getErrorCode() == code;
    }
}
