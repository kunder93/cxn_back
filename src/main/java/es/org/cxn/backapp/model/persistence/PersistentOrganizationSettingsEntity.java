package es.org.cxn.backapp.model.persistence;

/*-
 * #%L
 * CXN-back-app
 * %%
 * Copyright (C) 2022 - 2025 Círculo Xadrez Narón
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

import java.io.Serial;
import java.math.BigDecimal;

import es.org.cxn.backapp.model.OrganizationSettingsEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * Organization settings entity.
 *
 * <p>
 * This class represents the organization's financial settings and uses JPA
 * annotations for persistence.
 * </p>
 *
 * @author Santiago Paz Perez.
 */
@Data
@AllArgsConstructor
@Builder
@Entity(name = "OrganizationSettings")
@Table(name = "organizationsettings")
public class PersistentOrganizationSettingsEntity implements OrganizationSettingsEntity {

    /**
     * Serial UID for serialization.
     */
    @Serial
    private static final long serialVersionUID = 6723221225222346622L;

    /**
     * Organization settings identifier.
     */
    @Id
    private Short id;

    /**
     * Annual membership fee.
     */
    @Column(name = "membership_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal membershipFee;

    /**
     * Annual candidate membership fee.
     */
    @Column(name = "candidate_membership_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal candidateMembershipFee;

    /**
     * Federation fee.
     */
    @Column(name = "federate_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal federationFee;

    /**
     * Default constructor required by JPA.
     */
    public PersistentOrganizationSettingsEntity() {
        // Default constructor required by JPA.
    }
}