package co.com.nequi.model.store;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Store {
    String id;
    String name;
    String franchiseId;
}
