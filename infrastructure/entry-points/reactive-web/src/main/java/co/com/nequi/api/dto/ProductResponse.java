package co.com.nequi.api.dto;

import co.com.nequi.model.product.Product;

public record ProductResponse(String id, String name, Integer stock, String storeId) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getStock(), product.getStoreId());
    }
}
