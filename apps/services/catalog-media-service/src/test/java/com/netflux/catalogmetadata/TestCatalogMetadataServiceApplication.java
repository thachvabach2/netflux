package com.netflux.catalogmetadata;

import org.springframework.boot.SpringApplication;

public class TestCatalogMetadataServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(CatalogMetadataServiceApplication::main).with(TestcontainersConfiguration.class)
                .run(args);
    }

}
