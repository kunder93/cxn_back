package es.org.cxn.backapp.service;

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

import es.org.cxn.backapp.service.exceptions.RecoverPasswordServiceException;

/**
 * Service interface for password recovery operations using one-time tokens.
 */
public interface RecoverPasswordService {

    /**
     * Resets a user's password after validating a one-time recovery token and user
     * DNI.
     *
     * @param token       One-time recovery token sent to the user.
     * @param newPassword New password to set for the account.
     * @param dni         DNI identifying the user requesting the reset.
     * @throws RecoverPasswordServiceException If the token or user data is invalid
     *                                         or the reset fails.
     */
    void resetPassword(String token, String newPassword, String dni) throws RecoverPasswordServiceException;

    /**
     * Generates and sends a password recovery token to the specified user.
     *
     * @param email   Email address where the recovery token will be sent.
     * @param userDni DNI identifying the target user.
     * @throws RecoverPasswordServiceException If the user cannot be found or
     *                                         sending the token fails.
     */
    void sendToken(String email, String userDni) throws RecoverPasswordServiceException;

}
