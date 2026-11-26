package co.com.nequi.model.product;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Product {
    String id;
    String name;
    Integer stock;
    String storeId;
}
