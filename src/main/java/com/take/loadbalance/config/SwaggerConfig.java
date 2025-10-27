package com.take.loadbalance.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

@Configuration
@OpenAPIDefinition
public class SwaggerConfig {

    @Value("${spring.profiles.active}")
    private String profile;

    @Value("${external.ip.service-0}")
    private String service0Url;

    @Value("${external.ip.service-1}")
    private String service1Url;

    @Value("${external.ip.service-2}")
    private String service2Url;

    @Value("${external.ip.service-3}")
    private String service3Url;

    @Bean
    public OpenAPI customOpenAPI() {
        String securitySchemeName = "bearerAuth";
        Server server0 = new Server().url(service0Url);
        Server server1 = new Server().url(service1Url);
        Server server2 = new Server().url(service2Url);
        Server server3 = new Server().url(service3Url);
        return new OpenAPI()
                .info(
                        new io.swagger.v3.oas.models.info.Info()
                                .title("Load Balance API")
                                .version("version " + getTag() + " (" + profile + ")")
                                .description("API documentation for the POC System.")
                                .contact(new io.swagger.v3.oas.models.info.Contact().name("load-balance-api").url(getUrl()))
                                .license(new io.swagger.v3.oas.models.info.License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0.html"))
                )
                .servers(List.of(server0, server1, server2, server3))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components().addSecuritySchemes(securitySchemeName,
                        new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    public String getTag() {
        // try (FileInputStream fis = new FileInputStream(Objects.equals(profile, "dev") ? ".env" : "/app/.env")) {
        try (FileInputStream fis = new FileInputStream(".env")) {
            Properties props = new Properties();
            props.load(fis);
            return props.getProperty("TAG", "0.0.0");
        } catch (IOException e) {
            System.out.println("Could not load .env file, using default value.");
            return "0.0.0";
        }
    }

    // ไม่ให้ path /dear และ /adm/** แสดงบน Swagger UI แต่ API ใช้งานได้ปกติ (ปิดของ Tisc Excise)
    @Bean
    public OpenApiCustomizer hideSomePathsCustomizer() {
        return openApi -> {
            if (openApi.getPaths() != null) {
                openApi.getPaths().keySet().removeIf(path ->
                        path.equals("/dear") || path.startsWith("/adm/"));
            }
        };
    }

    public String getUrl(){
        return Objects.equals(profile, "dev") ? "https://youtu.be/dQw4w9WgXcQ?list=RDdQw4w9WgXcQ" : "http://localhost:4200/";
    }
    
}