package co.com.nequi.mongo.product;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
@CompoundIndex(name = "uk_product_store_name_key", def = "{'storeId': 1, 'nameKey': 1}", unique = true)
public class ProductDocument {

    @Id
    private String id;

    private String name;

    private String nameKey;

    private Integer stock;

    private String storeId;
}
