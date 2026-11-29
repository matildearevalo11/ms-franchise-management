package co.com.nequi.config;

import org.junit.jupiter.api.Test;
import org.reactivecommons.utils.ObjectMapper;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class ObjectMapperConfigTest {

    @Test
    void shouldRegisterTheReactiveCommonsObjectMapper() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(ObjectMapperConfig.class);

        assertThat(context.getBean(ObjectMapper.class)).isInstanceOf(ObjectMapperImp.class);

        context.close();
    }
}
