package co.com.nequi.mongo.config;

import co.com.bancolombia.secretsmanager.api.GenericManager;
import co.com.bancolombia.secretsmanager.api.exceptions.SecretException;
import co.com.bancolombia.secretsmanager.connector.AWSSecretManagerConnector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.mongodb.autoconfigure.MongoConnectionDetails;
import org.springframework.boot.mongodb.autoconfigure.MongoProperties;
import org.springframework.boot.mongodb.autoconfigure.PropertiesMongoConnectionDetails;
import org.springframework.boot.ssl.SslBundles;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("!local")
public class MongoConfig {

    @Bean
    public GenericManager secretManager(@Value("${aws.region}") String region) {
        return new AWSSecretManagerConnector(region);
    }

    @Bean
    public MongoDBSecret dbSecret(@Value("${aws.secret-name}") String secretName, GenericManager manager)
            throws SecretException {
        return manager.getSecret(secretName, MongoDBSecret.class);
    }

    @Bean
    public MongoConnectionDetails mongoConnectionDetails(MongoDBSecret secret, SslBundles sslBundles) {
        MongoProperties properties = new MongoProperties();
        properties.setUri(secret.getUri());
        return new PropertiesMongoConnectionDetails(properties, sslBundles);
    }
}
