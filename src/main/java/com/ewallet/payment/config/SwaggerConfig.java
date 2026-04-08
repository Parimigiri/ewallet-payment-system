package com.ewallet.payment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures the OpenAPI / Swagger UI documentation.
 *
 * Once the app starts, open: http://localhost:8080/swagger-ui.html
 * to see and test every API endpoint interactively.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI ewalletOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("E-Wallet Payment System API")
                        .description("""
                                Industry-standard Digital Wallet Payment System.
                                
                                Supports:
                                - Customer registration
                                - Wallet creation with multi-currency support
                                - Wallet top-up
                                - Payments from wallet to merchant
                                - Transaction history
                                - Double-entry bookkeeping ledger
                                """)
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("EWallet Team")
                                .email("dev@ewallet.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
