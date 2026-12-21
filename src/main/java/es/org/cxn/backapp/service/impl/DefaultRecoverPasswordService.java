package es.org.cxn.backapp.service.impl;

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

import java.io.IOException;
import java.util.Locale;

import jakarta.mail.MessagingException;

import org.springframework.security.authentication.ott.GenerateOneTimeTokenRequest;
import org.springframework.security.authentication.ott.OneTimeToken;
import org.springframework.security.authentication.ott.OneTimeTokenAuthenticationToken;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.stereotype.Service;

import com.google.common.base.Preconditions;

import es.org.cxn.backapp.service.EmailService;
import es.org.cxn.backapp.service.RecoverPasswordService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.exceptions.RecoverPasswordServiceException;
import es.org.cxn.backapp.service.exceptions.UserServiceException;

/**
 * Default implementation of {@link RecoverPasswordService} using one-time tokens.
 */
@Service
public final class DefaultRecoverPasswordService implements RecoverPasswordService {

    /**
     * Service used to generate, validate, and consume one-time recovery tokens.
     */
    private final OneTimeTokenService oneTimeTokenService;

    /**
     * Service responsible for sending password recovery emails.
     */
    private final EmailService emailService;

    /**
     * Service used to look up and update user account data.
     */
    private final UserService userService;

    /**
     * Constructs a {@code DefaultRecoverPasswordService} with required dependencies.
     *
     * @param oneTimeTokenServ Service for generating and consuming one-time tokens.
     * @param emailServ        Service for sending recovery emails.
     * @param userServ         Service for user lookup and password updates.
     * @throws NullPointerException If any dependency is {@code null}.
     */
    public DefaultRecoverPasswordService(final OneTimeTokenService oneTimeTokenServ, final EmailService emailServ,
            final UserService userServ) {
        oneTimeTokenService = Preconditions.checkNotNull(oneTimeTokenServ,
                "Received a null pointer as one time token service.");
        emailService = Preconditions.checkNotNull(emailServ, "Received a null pointer as email service.");
        userService = Preconditions.checkNotNull(userServ, "Received a null pointer as user service.");
    }

    /**
     * Normalizes an email address by trimming whitespace and converting to lowercase.
     *
     * @param email Raw email address.
     * @return Normalized email address, or {@code null} if {@code email} is {@code null}.
     */
    private String normalizeEmail(final String email) {
        return email != null ? email.trim().toLowerCase(Locale.ROOT) : null;
    }

    @Override
    public void resetPassword(final String token, final String newPassword, final String dni)
            throws RecoverPasswordServiceException {
        final OneTimeToken verifiedToken = oneTimeTokenService.consume(new OneTimeTokenAuthenticationToken(token));
        // Verify token not null.
        if (verifiedToken == null) {
            throw new RecoverPasswordServiceException("Token inválido o expirado");
        }
        try {
            final var userByDni = userService.findByDni(dni);
            if (!userByDni.getEmail().equals(verifiedToken.getUsername())) {
                throw new RecoverPasswordServiceException("Diferent token and/or user dni.");
            }
            userService.recoverPassword(verifiedToken.getUsername(), newPassword);
        } catch (UserServiceException e) {
            throw new RecoverPasswordServiceException("User not found.", e);
        }

    }

    @Override
    public void sendToken(final String email, final String userDni) throws RecoverPasswordServiceException {
        try {
            final var normEmail = normalizeEmail(email);
            final var userByEmail = userService.findByEmail(normEmail);
            final var userByDni = userService.findByDni(userDni);
            if (!userByEmail.equals(userByDni)) {
                throw new RecoverPasswordServiceException("User dni and user email not equals.");
            }
            final OneTimeToken token = oneTimeTokenService.generate(new GenerateOneTimeTokenRequest(normEmail));
            emailService.sendRecoverPasswordEmail(normEmail, userDni, token.getTokenValue());
        } catch (MessagingException | IOException | UserServiceException e) {
            throw new RecoverPasswordServiceException("Cannot send token.", e);
        }
    }

}
