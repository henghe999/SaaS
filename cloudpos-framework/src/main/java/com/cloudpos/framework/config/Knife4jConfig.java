package com.cloudpos.framework.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2WebMvc;

/**
 * Knife4j and Swagger configuration for the CloudPOS API set.
 */
@Configuration
@EnableSwagger2WebMvc
public class Knife4jConfig {

    /**
     * Builds the shared Swagger docket for platform and merchant APIs.
     *
     * @return Swagger docket configuration
     */
    @Bean
    public Docket cloudposApi() {
        return new Docket(DocumentationType.SWAGGER_2)
            .apiInfo(apiInfo())
            .select()
            .apis(RequestHandlerSelectors.basePackage("com.cloudpos"))
            .paths(PathSelectors.any())
            .build();
    }

    /**
     * Creates the top-level API document metadata.
     *
     * @return API metadata
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
            .title("CloudPOS API")
            .description("CloudPOS multi-tenant SaaS API documentation")
            .version("1.0.0")
            .build();
    }
}
