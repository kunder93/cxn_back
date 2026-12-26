package es.org.cxn.backapp.service.impl;

/*-
 * #%L
 * CXN-back-app
 * %%
 * Copyright (C) 2022 - 2026 Círculo Xadrez Narón
 * %%
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation
 * the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the
 * Software is furnished to do so, subject to the following conditions:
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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.org.cxn.backapp.model.OrganizationNotificationEmailEntity;
import es.org.cxn.backapp.model.persistence.PersistentOrganizationNotificationEmailEntity;
import es.org.cxn.backapp.repository.OrganizationNotificationEmailEntityRepository;
import es.org.cxn.backapp.service.OrganizationNotificationEmailService;

/**
 * Default implementation of {@link OrganizationNotificationEmailService}.
 *
 * @author Santiago Paz Perez.
 */
@Service
public class DefaultOrganizationNotificationEmailService implements OrganizationNotificationEmailService {

    /**
     * Repository for organization notification email entities.
     */
    private final OrganizationNotificationEmailEntityRepository emailRepository;

    /**
     * Maximum number of configured notification email addresses.
     */
    private final int maxNotificationEmails;

    /**
     * Constructs the service with the specified repository and configuration.
     *
     * @param repository            the notification email repository.
     * @param maxNotificationEmails the maximum number of notification email
     *                              addresses.
     */
    public DefaultOrganizationNotificationEmailService(
            final OrganizationNotificationEmailEntityRepository repository,
            @Value("${app.organization.notifications.max-emails}") final int maxNotificationEmails) {
        this.emailRepository = repository;
        this.maxNotificationEmails = maxNotificationEmails;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<OrganizationNotificationEmailEntity> getAll() {
        return List.copyOf(emailRepository.findAll());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public OrganizationNotificationEmailEntity add(final String email) {
        if (emailRepository.count() >= maxNotificationEmails) {
            throw new IllegalStateException(
                    "The maximum number of notification email addresses is " + maxNotificationEmails + ".");
        }

        final var notificationEmail = new PersistentOrganizationNotificationEmailEntity();
        notificationEmail.setEmail(email.trim());

        return emailRepository.save(notificationEmail);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void remove(final Long id) {
        if (!emailRepository.existsById(id)) {
            throw new IllegalArgumentException("Notification email not found.");
        }

        emailRepository.deleteById(id);
    }
}