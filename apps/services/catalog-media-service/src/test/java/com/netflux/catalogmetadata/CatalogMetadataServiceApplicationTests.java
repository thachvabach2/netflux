package com.netflux.catalogmetadata;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CatalogMetadataServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
