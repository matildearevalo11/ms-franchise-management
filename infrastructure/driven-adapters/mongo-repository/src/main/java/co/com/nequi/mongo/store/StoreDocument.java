package co.com.nequi.mongo.store;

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
@Document(collection = "stores")
@CompoundIndex(name = "uk_store_franchise_name_key", def = "{'franchiseId': 1, 'nameKey': 1}", unique = true)
public class StoreDocument {

    @Id
    private String id;

    private String name;

    private String nameKey;

    private String franchiseId;
}
