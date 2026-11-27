package co.com.nequi.api.dto;

import co.com.nequi.model.product.Product;
import co.com.nequi.model.store.StoreTopProduct;

public record StoreTopProductResponse(String storeId, String storeName, TopProduct product) {

    public static StoreTopProductResponse from(StoreTopProduct storeTopProduct) {
        Product product = storeTopProduct.getProduct();
        return new StoreTopProductResponse(storeTopProduct.getStoreId(), storeTopProduct.getStoreName(),
                new TopProduct(product.getId(), product.getName(), product.getStock()));
    }

    public record TopProduct(String id, String name, Integer stock) {
    }
}
