
package com.optiplan.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI optiPlanOpenAPI() {

        Contact contact = new Contact()
                .name("OptiPlan Development Team");

        Info information = new Info()
                .title("OptiPlan - Intelligent Resource Allocation Engine")
                .version("1.0.0")
                .description("""
                        OptiPlan is an intelligent resource allocation
                        engine that solves the 0/1 Knapsack Problem.

                        It compares three optimization strategies:
                        - Brute Force
                        - Greedy Algorithm
                        - Dynamic Programming

                        The system evaluates project proposals against
                        a fixed budget to maximize total benefit.

                        The API supports project optimization and
                        system health monitoring.
                        """)
                .contact(contact);

        Server localServer = new Server()
                .url("http://localhost:8080")
                .description("Local development server");

        return new OpenAPI()
                .info(information)
                .servers(List.of(localServer));
    }
}
