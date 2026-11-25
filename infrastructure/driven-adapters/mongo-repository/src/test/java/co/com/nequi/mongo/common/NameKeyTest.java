package co.com.nequi.mongo.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NameKeyTest {

    @Test
    void shouldLowerCaseTheName() {
        assertThat(NameKey.of("Burger TOWN")).isEqualTo("burger town");
    }
}
