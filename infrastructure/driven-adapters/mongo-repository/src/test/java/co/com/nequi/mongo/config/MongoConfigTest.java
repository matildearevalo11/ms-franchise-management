package co.com.nequi.mongo.config;

import co.com.bancolombia.secretsmanager.api.GenericManager;
import co.com.bancolombia.secretsmanager.api.exceptions.SecretException;
import org.junit.jupiter.api.Test;
import org.springframework.boot.mongodb.autoconfigure.MongoConnectionDetails;
import org.springframework.boot.ssl.SslBundles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MongoConfigTest {

    private final MongoConfig mongoConfig = new MongoConfig();

    @Test
    void shouldReadDatabaseSecretByName() throws SecretException {
        GenericManager manager = mock(GenericManager.class);
        MongoDBSecret secret = new MongoDBSecret("mongodb+srv://cluster.example.net/franchises");
        when(manager.getSecret("ms-franchise-management/dev/mongodb", MongoDBSecret.class)).thenReturn(secret);

        assertThat(mongoConfig.dbSecret("ms-franchise-management/dev/mongodb", manager)).isSameAs(secret);
    }

    @Test
    void shouldBuildConnectionDetailsFromSecretUri() {
        MongoDBSecret secret = new MongoDBSecret("mongodb://localhost:27017/franchises");

        MongoConnectionDetails details = mongoConfig.mongoConnectionDetails(secret, mock(SslBundles.class));

        assertThat(details.getConnectionString().getDatabase()).isEqualTo("franchises");
    }

    @Test
    void shouldCreateSecretManagerForRegion() {
        assertThat(mongoConfig.secretManager("us-east-1")).isNotNull();
    }
}
