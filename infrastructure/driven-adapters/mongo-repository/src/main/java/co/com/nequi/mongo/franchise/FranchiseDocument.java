package co.com.nequi.mongo.franchise;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "franchises")
public record FranchiseDocument(
        @Id String id,
        String name,
        @Indexed(name = "uk_franchise_name_key", unique = true) String nameKey) {
}
