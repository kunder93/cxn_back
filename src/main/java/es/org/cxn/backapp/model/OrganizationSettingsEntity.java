
package es.org.cxn.backapp.model;

/*-
 * #%L
 * back-app
 * %%
 * Copyright (C) 2022 - 2025 Circulo Xadrez Naron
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

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Entity for organization settings.
 *
 * @author Santiago Paz Perez
 */
public interface OrganizationSettingsEntity extends Serializable {

    /**
     * Returns the organization settings identifier.
     *
     * @return the settings identifier.
     */
    Short getId();

    /**
     * Sets the organization settings identifier.
     *
     * @param id the settings identifier.
     */
    void setId(Short id);

    /**
     * Returns the annual membership fee.
     *
     * @return the annual membership fee.
     */
    BigDecimal getMembershipFee();

    /**
     * Sets the annual membership fee.
     *
     * @param membershipFee the annual membership fee.
     */
    void setMembershipFee(BigDecimal membershipFee);

    /**
     * Returns the annual candidate membership fee.
     *
     * @return the annual candidate membership fee.
     */
    BigDecimal getCandidateMembershipFee();

    /**
     * Sets the annual candidate membership fee.
     *
     * @param candidateMembershipFee the annual candidate membership fee.
     */
    void setCandidateMembershipFee(BigDecimal candidateMembershipFee);

    /**
     * Returns the federation fee.
     *
     * @return the federation fee.
     */
    BigDecimal getFederationFee();

    /**
     * Sets the federation fee.
     *
     * @param federationFee the federation fee.
     */
    void setFederationFee(BigDecimal federationFee);
}
