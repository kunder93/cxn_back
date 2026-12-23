
package es.org.cxn.backapp.config;

/*-
 * #%L
 * CXN-back-app
 * %%
 * Copyright (C) 2022 - 2026 Círculo Xadrez Narón
 * %%
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 * #L%
 */

import java.util.List;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

/**
 * Configuration class for setting up OpenAPI documentation.
 *
 * @author Santiago Paz
 */
@Configuration
@EnableConfigurationProperties(OpenApiProperties.class)
public class OpenApiConfig {

    /** OpenAPI documentation properties. */
    private final OpenApiProperties properties;

    /**
     * Creates the OpenAPI configuration.
     *
     * @param properties OpenAPI configuration properties
     */
    public OpenApiConfig(final OpenApiProperties properties) {
        this.properties = properties;
    }

    /**
     * Configures the OpenAPI bean with the API's metadata.
     *
     * @return a configured {@link OpenAPI} instance
     */
    @Bean
    public OpenAPI customOpenAPI() {
        final OpenApiProperties.ContactProperties contactProperties = properties.contact();
        final OpenApiProperties.LicenseProperties licenseProperties = properties.license();
        final OpenApiProperties.ServerProperties serverProperties = properties.server();

        return new OpenAPI()
                .info(new Info()
                        .title(properties.title())
                        .description(properties.description())
                        .version(properties.version())
                        .contact(new Contact()
                                .name(contactProperties.name())
                                .email(contactProperties.email())
                                .url(contactProperties.url()))
                        .license(new License()
                                .name(licenseProperties.name())
                                .url(licenseProperties.url())))
                .servers(List.of(new Server()
                        .url(serverProperties.url())
                        .description(serverProperties.description())));
    }

}
