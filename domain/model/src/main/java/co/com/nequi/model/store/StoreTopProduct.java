package co.com.nequi.model.store;

import co.com.nequi.model.product.Product;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class StoreTopProduct {
    String storeId;
    String storeName;
    Product product;
}
