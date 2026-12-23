package es.org.cxn.backapp.test.unit.controller;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.ott.OneTimeToken;
import org.springframework.security.authentication.ott.OneTimeTokenAuthenticationToken;
import org.springframework.security.authentication.ott.OneTimeTokenService;
import org.springframework.web.server.ResponseStatusException;

import es.org.cxn.backapp.controller.OTTController;
import es.org.cxn.backapp.model.form.requests.OTTRequest;
import es.org.cxn.backapp.model.form.requests.ResetPasswordRequest;
import es.org.cxn.backapp.service.RecoverPasswordService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.exceptions.RecoverPasswordServiceException;
import es.org.cxn.backapp.service.exceptions.UserServiceException;

/**
 * Unit tests for {@link OTTController}.
 */
@ExtendWith(MockitoExtension.class)
class OTTControllerTest {

    /** Sample email fixture. */
    private static final String TEST_EMAIL = "socio@cxn.org";

    /** Sample DNI fixture. */
    private static final String TEST_DNI = "12345678A";

    /** Sample one-time token fixture. */
    private static final String TEST_TOKEN = "ott-token-123";

    /** Sample new password fixture. */
    private static final String NEW_PASSWORD = "NewSecurePassword123!";

    /** Mocked one-time token service. */
    @Mock
    private OneTimeTokenService oneTimeTokenService;

    /** Mocked user service. */
    @Mock
    private UserService userService;

    /** Mocked recover password service. */
    @Mock
    private RecoverPasswordService recoverPasswordService;

    /** Controller under test. */
    private OTTController ottController;

    /**
     * Creates a new {@code OTTControllerTest} instance for JUnit 5 execution.
     */
    OTTControllerTest() {
    }

    /**
     * Initializes the controller with mocked dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        ottController = new OTTController(oneTimeTokenService, userService, recoverPasswordService);
    }

    /**
     * Verifies constructor throws {@link NullPointerException} when {@link OneTimeTokenService} is null.
     */
    @Test
    @DisplayName("Constructor rejects null OneTimeTokenService")
    void constructorNullTokenService() {
        assertThrows(
                NullPointerException.class,
                () -> new OTTController(null, userService, recoverPasswordService));
    }

    /**
     * Verifies constructor throws {@link NullPointerException} when {@link UserService} is null.
     */
    @Test
    @DisplayName("Constructor rejects null UserService")
    void constructorNullUserService() {
        assertThrows(
                NullPointerException.class,
                () -> new OTTController(oneTimeTokenService, null, recoverPasswordService));
    }

    /**
     * Verifies constructor throws {@link NullPointerException} when {@link RecoverPasswordService} is null.
     */
    @Test
    @DisplayName("Constructor rejects null RecoverPasswordService")
    void constructorNullRecoverPasswordService() {
        assertThrows(
                NullPointerException.class,
                () -> new OTTController(oneTimeTokenService, userService, null));
    }

    /**
     * Verifies {@code requestOTT} sends the token and returns {@code 200 OK}.
     *
     * @throws RecoverPasswordServiceException never in this happy-path test.
     */
    @Test
    @DisplayName("requestOTT returns 200 OK when token is sent")
    void requestOTTSuccess() throws RecoverPasswordServiceException {
        final var request = new OTTRequest(TEST_EMAIL, TEST_DNI);

        final ResponseEntity<String> response = ottController.requestOTT(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("If the account exists, a recovery token has been sent.", response.getBody());
        verify(recoverPasswordService).sendToken(TEST_EMAIL, TEST_DNI);
    }

    /**
     * Verifies {@code requestOTT} maps {@link RecoverPasswordServiceException} to {@code 400 Bad Request}.
     *
     * @throws RecoverPasswordServiceException expected exception thrown by mocked service.
     */
    @Test
    @DisplayName("requestOTT throws 400 ResponseStatusException on service error")
    void requestOTTServiceException() throws RecoverPasswordServiceException {
        final var request = new OTTRequest(TEST_EMAIL, TEST_DNI);
        doThrow(new RecoverPasswordServiceException("Send failed"))
                .when(recoverPasswordService)
                .sendToken(TEST_EMAIL, TEST_DNI);

        final ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> ottController.requestOTT(request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals("Send failed", ex.getReason());
    }

    /**
     * Verifies {@code resetPassword} consumes a valid token, updates the password, and returns {@code 200 OK}.
     *
     * @throws UserServiceException never in this happy-path test.
     */
    @Test
    @DisplayName("resetPassword returns 200 OK when token is valid")
    void resetPasswordSuccess() throws UserServiceException {
        final var request = new ResetPasswordRequest(TEST_TOKEN, NEW_PASSWORD, TEST_DNI);
        final var token = mock(OneTimeToken.class);
        when(token.getUsername()).thenReturn(TEST_EMAIL);
        when(oneTimeTokenService.consume(any(OneTimeTokenAuthenticationToken.class))).thenReturn(token);

        final ResponseEntity<String> response = ottController.resetPassword(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Tu contraseña ha sido actualizada correctamente.", response.getBody());
        verify(userService).recoverPassword(TEST_EMAIL, NEW_PASSWORD);
    }

    /**
     * Verifies {@code resetPassword} returns {@code 400 Bad Request} when the consumed token is null.
     *
     * @throws UserServiceException if verifying that {@code userService.recoverPassword} is never called fails.
     */
    @Test
    @DisplayName("resetPassword returns 400 when token is null")
    void resetPasswordNullToken() throws UserServiceException {
        final var request = new ResetPasswordRequest(TEST_TOKEN, NEW_PASSWORD, TEST_DNI);
        when(oneTimeTokenService.consume(any(OneTimeTokenAuthenticationToken.class))).thenReturn(null);

        final ResponseEntity<String> response = ottController.resetPassword(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Token inválido o expirado.", response.getBody());
        verify(userService, never()).recoverPassword(any(), any());
    }

    /**
     * Verifies {@code resetPassword} returns {@code 400 Bad Request} on {@link UserServiceException}.
     *
     * @throws UserServiceException expected exception thrown by mocked service.
     */
    @Test
    @DisplayName("resetPassword returns 400 on UserServiceException")
    void resetPasswordUserServiceException() throws UserServiceException {
        final var request = new ResetPasswordRequest(TEST_TOKEN, NEW_PASSWORD, TEST_DNI);
        final var token = mock(OneTimeToken.class);
        when(token.getUsername()).thenReturn(TEST_EMAIL);
        when(oneTimeTokenService.consume(any(OneTimeTokenAuthenticationToken.class))).thenReturn(token);
        doThrow(new UserServiceException("User not found"))
                .when(userService)
                .recoverPassword(TEST_EMAIL, NEW_PASSWORD);

        final ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> {
                    final ResponseEntity<String> res = ottController.resetPassword(request);
                    if (res.getStatusCode() != HttpStatus.OK) {
                        throw new ResponseStatusException(res.getStatusCode(), res.getBody());
                    }
                });

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    /**
     * Verifies {@code resetPassword} returns {@code 400 Bad Request} on {@link IllegalArgumentException}.
     */
    @Test
    @DisplayName("resetPassword returns 400 on IllegalArgumentException")
    void resetPasswordIllegalArgumentException() {
        final var request = new ResetPasswordRequest(TEST_TOKEN, NEW_PASSWORD, TEST_DNI);
        when(oneTimeTokenService.consume(any(OneTimeTokenAuthenticationToken.class)))
                .thenThrow(new IllegalArgumentException("Invalid token"));

        final ResponseStatusException responseEx = assertThrows(
                ResponseStatusException.class,
                () -> {
                    final ResponseEntity<String> res = ottController.resetPassword(request);
                    assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
                    assertEquals("Token inválido o expirado.", res.getBody());
                    throw new ResponseStatusException(res.getStatusCode(), res.getBody());
                });

        assertEquals(HttpStatus.BAD_REQUEST, responseEx.getStatusCode());
    }
}
