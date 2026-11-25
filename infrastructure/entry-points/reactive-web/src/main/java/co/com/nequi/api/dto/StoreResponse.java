package co.com.nequi.api.dto;

import co.com.nequi.model.store.Store;

public record StoreResponse(String id, String name, String franchiseId) {

    public static StoreResponse from(Store store) {
        return new StoreResponse(store.getId(), store.getName(), store.getFranchiseId());
    }
}
