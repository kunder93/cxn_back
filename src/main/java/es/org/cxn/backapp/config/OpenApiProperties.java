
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

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for OpenAPI documentation.
 *
 * @param title       API title
 * @param description API description
 * @param version     API version
 * @param contact     API contact information
 * @param license     API license information
 * @param server      API server information
 *
 * @author Santiago Paz
 */
@ConfigurationProperties(prefix = "app.openapi")
public record OpenApiProperties(
        String title,
        String description,
        String version,
        ContactProperties contact,
        LicenseProperties license,
        ServerProperties server) {

    /**
     * OpenAPI contact information.
     *
     * @param name  contact name
     * @param email contact email
     * @param url   contact URL
     */
    public record ContactProperties(String name, String email, String url) {
    }

    /**
     * OpenAPI license information.
     *
     * @param name license name
     * @param url  license URL
     */
    public record LicenseProperties(String name, String url) {
    }

    /**
     * OpenAPI server information.
     *
     * @param url         server URL
     * @param description server description
     */
    public record ServerProperties(String url, String description) {
    }

}
