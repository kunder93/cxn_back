
package es.org.cxn.backapp.service.impl;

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

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.org.cxn.backapp.model.persistence.PersistentOrganizationSettingsEntity;
import es.org.cxn.backapp.repository.OrganizationSettingsEntityRepository;
import es.org.cxn.backapp.service.OrganizationSettingsService;

/**
 * Default implementation of {@link OrganizationSettingsService}.
 *
 * @see OrganizationSettingsService
 * @see OrganizationSettingsEntityRepository
 */
@Service
public final class DefaultOrganizationSettingsService implements OrganizationSettingsService {

    /**
     * Organization settings id. Row where are stored all organziation settings
     */
    private static final Short ORGANIZATION_SETTINGS_ID = 1;

    /**
     * Organization settings repository.
     */
    private final OrganizationSettingsEntityRepository organizationSettingsRepo;

    /**
     * Constructs a new DefaultOrganizationSettingsService.
     *
     * @param repoOrgSet the organization settings repository.
     */
    public DefaultOrganizationSettingsService(final OrganizationSettingsEntityRepository repoOrgSet) {
        this.organizationSettingsRepo = repoOrgSet;
    }

    /**
     * Retrieves the organization settings.
     *
     * @return the organization settings.
     * @throws IllegalStateException if the settings have not been initialized.
     */
    public PersistentOrganizationSettingsEntity getSettings() {
        return organizationSettingsRepo.findById(ORGANIZATION_SETTINGS_ID)
                .orElseThrow(() -> new IllegalStateException(
                        "Organization settings have not been initialized."));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal getMembershipFee() {
        return getSettings().getMembershipFee();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal getCandidateMembershipFee() {
        return getSettings().getCandidateMembershipFee();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal getFederationFee() {
        return getSettings().getFederationFee();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void updateFees(
            final BigDecimal membershipFee,
            final BigDecimal candidateMembershipFee,
            final BigDecimal federationFee) {

        final var settings = getSettings();

        settings.setMembershipFee(membershipFee);
        settings.setCandidateMembershipFee(candidateMembershipFee);
        settings.setFederationFee(federationFee);

        organizationSettingsRepo.save(settings);
    }

}
