
package es.org.cxn.backapp.controller.entity;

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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
 * OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 * #L%
 */

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import es.org.cxn.backapp.model.form.requests.AddOrganizationNotificationEmailRequest;
import es.org.cxn.backapp.model.form.responses.OrganizationNotificationEmailResponse;
import es.org.cxn.backapp.service.OrganizationNotificationEmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

/**
 * REST controller for managing organization notification email addresses.
 *
 * @author Santiago Paz Perez.
 */
@RestController
@RequestMapping("/api/organizationNotificationEmails")
@PreAuthorize("hasRole('ADMIN') or hasRole('PRESIDENTE') or hasRole('TESORERO')")
public class OrganizationNotificationEmailsController {

    /**
     * Service responsible for managing organization notification email addresses.
     */
    private final OrganizationNotificationEmailService emailService;

    /**
     * Constructs the controller with the specified service.
     *
     * @param service the organization notification email service.
     */
    public OrganizationNotificationEmailsController(final OrganizationNotificationEmailService service) {
        this.emailService = service;
    }

    /**
     * Retrieves all configured organization notification email addresses.
     *
     * @return the configured email addresses.
     */
    @Operation(summary = "Get all organization notification email addresses", description = "Retrieves all email addresses configured to receive organization notifications. "
            + "Requires ADMIN, PRESIDENTE or TESORERO role.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email addresses retrieved successfully.", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = OrganizationNotificationEmailResponse.class)))),
            @ApiResponse(responseCode = "401", description = "Authentication is required.", content = @Content),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions.", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<OrganizationNotificationEmailResponse>> getAll() {
        final var emails = emailService.getAll().stream()
                .map(OrganizationNotificationEmailResponse::new)
                .toList();

        return ResponseEntity.ok(emails);
    }

    /**
     * Adds a new organization notification email address.
     *
     * @param request the request containing the email address.
     * @return the created email address.
     */
    @Operation(summary = "Add an organization notification email address", description = "Adds a new email address to receive organization notifications. "
            + "The maximum number of configured addresses is controlled by application configuration.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Email address created successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = OrganizationNotificationEmailResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid email address.", content = @Content),
            @ApiResponse(responseCode = "401", description = "Authentication is required.", content = @Content),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions.", content = @Content),
            @ApiResponse(responseCode = "409", description = "Maximum number of email addresses reached or email already exists.", content = @Content)
    })
    @PostMapping
    public ResponseEntity<OrganizationNotificationEmailResponse> add(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Email address to configure for organization notifications.", required = true, content = @Content(schema = @Schema(implementation = AddOrganizationNotificationEmailRequest.class))) @Valid @RequestBody final AddOrganizationNotificationEmailRequest request) {
        try {
            final var createdEmail = emailService.add(request.email());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new OrganizationNotificationEmailResponse(createdEmail));

        } catch (IllegalStateException | DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage(), e);
        }
    }

    /**
     * Removes an organization notification email address.
     *
     * @param id the identifier of the email address to remove.
     * @return HTTP 204 if the email address was successfully removed.
     */
    @Operation(summary = "Remove an organization notification email address", description = "Removes a configured notification email address using its identifier.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Email address removed successfully.", content = @Content),
            @ApiResponse(responseCode = "401", description = "Authentication is required.", content = @Content),
            @ApiResponse(responseCode = "403", description = "Insufficient permissions.", content = @Content),
            @ApiResponse(responseCode = "404", description = "Email address not found.", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(
            @Parameter(description = "Identifier of the notification email address.", example = "1", required = true) @PathVariable final Long id) {
        try {
            emailService.remove(id);
            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }
}
