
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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 * #L%
 */

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.org.cxn.backapp.model.OrganizationSettingsEntity;
import es.org.cxn.backapp.model.form.requests.UpdateOrganizationFeesRequest;
import es.org.cxn.backapp.model.form.responses.OrganizationFeesResponse;
import es.org.cxn.backapp.service.OrganizationSettingsService;
import jakarta.validation.Valid;

/**
 * REST controller for organization settings.
 *
 * @author Santiago Paz
 */
@RestController
@RequestMapping("/api/organizationSettings")
public class OrganizationSettingsController {

    /**
     * The organization settings service.
     */
    private final OrganizationSettingsService organizationSettingsService;

    /**
     * Constructs a controller with the specified dependencies.
     *
     * @param service organization settings service.
     */
    public OrganizationSettingsController(final OrganizationSettingsService service) {
        organizationSettingsService = service;
    }

    /**
     * Retrieves the requested organization fees.
     *
     * <p>
     * If no fee is explicitly requested, all fees are returned.
     * </p>
     *
     * @param membershipFee          whether to include the membership fee.
     * @param candidateMembershipFee whether to include the candidate membership
     *                               fee.
     * @param federationFee          whether to include the federation fee.
     * @return the requested organization fees.
     */
    @GetMapping(path = "/fees")
    public ResponseEntity<OrganizationFeesResponse> getFees(
            @RequestParam(defaultValue = "false") final boolean membershipFee,
            @RequestParam(defaultValue = "false") final boolean candidateMembershipFee,
            @RequestParam(defaultValue = "false") final boolean federationFee) {

        final boolean includeAllFees = !membershipFee && !candidateMembershipFee && !federationFee;

        final OrganizationSettingsEntity settings = organizationSettingsService.getSettings();

        final OrganizationFeesResponse response = new OrganizationFeesResponse(
                includeAllFees || membershipFee ? settings.getMembershipFee() : null,
                includeAllFees || candidateMembershipFee ? settings.getCandidateMembershipFee() : null,
                includeAllFees || federationFee ? settings.getFederationFee() : null);

        return ResponseEntity.ok(response);
    }

    /**
     * Updates the organization fees.
     *
     * @param request the organization fees to update.
     * @return HTTP status 204 when the fees have been updated successfully.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'PRESIDENTE', 'TESORERO')")
    @PutMapping(path = "/fees")
    public ResponseEntity<Void> updateFees(
            @Valid @RequestBody final UpdateOrganizationFeesRequest request) {

        organizationSettingsService.updateFees(
                request.membershipFee(),
                request.candidateMembershipFee(),
                request.federationFee());

        return ResponseEntity.noContent().build();
    }
}
