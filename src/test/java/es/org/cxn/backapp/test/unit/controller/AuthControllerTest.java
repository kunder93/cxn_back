
package es.org.cxn.backapp.test.unit.controller;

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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
 * OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL
 * THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS
 * IN THE SOFTWARE.
 * #L%
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;

import es.org.cxn.backapp.controller.AuthController;
import es.org.cxn.backapp.model.UserRoleName;
import es.org.cxn.backapp.model.form.requests.AuthenticationRequest;
import es.org.cxn.backapp.model.form.requests.SignUpRequestForm;
import es.org.cxn.backapp.model.form.requests.UnsubscribeRequest;
import es.org.cxn.backapp.model.form.responses.user.auth.AuthenticationResponse;
import es.org.cxn.backapp.model.form.responses.user.auth.SignUpResponseForm;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;
import es.org.cxn.backapp.model.persistence.user.UserType;
import es.org.cxn.backapp.security.DefaultJwtUtils;
import es.org.cxn.backapp.security.MyPrincipalUser;
import es.org.cxn.backapp.service.OrganizationNotificationEmailService;
import es.org.cxn.backapp.service.RoleService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.dto.UserRegistrationDetailsDto;
import es.org.cxn.backapp.service.exceptions.UserServiceException;
import es.org.cxn.backapp.service.impl.DefaultEmailService;
import jakarta.mail.MessagingException;

/**
 * Unit tests for {@link AuthController}.
 *
 * <p>
 * Covers authentication, registration, unsubscription, error mapping to
 * {@link ResponseStatusException}, and security
 * context edge cases.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

        /** Sample DNI used to populate registration test fixtures. */
        private static final String TEST_DNI = "12345678A";

        /** Sample given name used in registration and email verification assertions. */
        private static final String TEST_FIRST_NAME = "Ana";

        /** Sample paternal surname used in registration test fixtures. */
        private static final String TEST_LAST_NAME_1 = "Pérez";

        /** Sample maternal surname used in registration test fixtures. */
        private static final String TEST_LAST_NAME_2 = "López";

        /**
         * Sample birth year used when constructing {@link java.time.LocalDate}
         * fixtures.
         */
        private static final int TEST_BIRTH_YEAR = 1995;

        /**
         * Sample birth month (1-12) used when constructing {@link java.time.LocalDate}
         * fixtures.
         */
        private static final int TEST_BIRTH_MONTH = 5;

        /**
         * Sample day of month used when constructing {@link java.time.LocalDate}
         * fixtures.
         */
        private static final int TEST_BIRTH_DAY = 10;

        /** Sample gender code used in registration test fixtures. */
        private static final String TEST_GENDER = "F";

        /** Sample postal code used in registration test fixtures. */
        private static final String TEST_POSTAL_CODE = "15570";

        /** Sample door/apartment identifier used in registration test fixtures. */
        private static final String TEST_DOOR = "1";

        /** Sample building name used in registration test fixtures. */
        private static final String TEST_BUILDING = "Edificio Central";

        /** Sample street name used in registration test fixtures. */
        private static final String TEST_STREET = "Calle Real";

        /** Sample municipality name used in registration test fixtures. */
        private static final String TEST_CITY = "Narón";

        /** Sample club member number used in registration test fixtures. */
        private static final int TEST_MEMBER_NUMBER = 724;

        /** Sample province name used in registration test fixtures. */
        private static final String TEST_PROVINCE = "A Coruña";

        /**
         * Sample user email used for authentication, registration, and unsubscription
         * tests.
         */
        private static final String TEST_EMAIL = "socio@cxn.org";

        /** Sample raw password used for credential and unsubscription tests. */
        private static final String TEST_PASSWORD = "SecretPassword123!";

        /** Sample JWT string returned by the mocked token generator. */
        private static final String TEST_JWT = "jwt-token-value";

        /** Mocked user management service. */
        @Mock
        private UserService userService;

        /** Mocked Spring Security authentication manager. */
        @Mock
        private AuthenticationManager authManager;

        /** Mocked organization notification email service. */
        @Mock
        private OrganizationNotificationEmailService organizationNotificationEmailService;

        /** Mocked user details loader used to build JWT claims. */
        @Mock
        private UserDetailsService userDetailsService;

        /** Mocked email service for registration notifications. */
        @Mock
        private DefaultEmailService emailService;

        /** Mocked JWT utility for issuing tokens. */
        @Mock
        private DefaultJwtUtils jwtUtils;

        /** Mocked role service for assigning default membership roles. */
        @Mock
        private RoleService roleService;

        /** Controller under test with mocked dependencies injected. */
        @InjectMocks
        private AuthController authController;

        /**
         * Creates a new {@code AuthControllerTest} instance for JUnit 5 and Mockito
         * execution.
         */
        AuthControllerTest() {
        }

        /**
         * Clears the {@link SecurityContextHolder} before each test to prevent
         * cross-test leakage.
         */
        @BeforeEach
        void setUp() {
                SecurityContextHolder.clearContext();
        }

        /**
         * Clears the {@link SecurityContextHolder} after each test to leave a clean
         * thread state.
         */
        @AfterEach
        void tearDown() {
                SecurityContextHolder.clearContext();
        }

        // -------------------------------------------------------------------------
        // Authentication
        // -------------------------------------------------------------------------

        /**
         * Verifies that {@code authenticateUser} returns HTTP {@code 200 OK} with the
         * generated JWT, forwards the
         * credentials in a {@link UsernamePasswordAuthenticationToken}, and loads user
         * details when credentials are valid.
         */
        @Test
        @DisplayName("authenticateUser returns 200 OK and JWT when credentials are valid")
        void authenticateUserSuccess() {
                final var request = new AuthenticationRequest(TEST_EMAIL, TEST_PASSWORD);
                final var principal = mock(MyPrincipalUser.class);

                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenReturn(mock(org.springframework.security.core.Authentication.class));
                when(userDetailsService.loadUserByUsername(TEST_EMAIL)).thenReturn(principal);
                when(jwtUtils.generateToken(principal)).thenReturn(TEST_JWT);

                final ResponseEntity<AuthenticationResponse> response = authController.authenticateUser(request);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertNotNull(response.getBody());
                assertEquals(TEST_JWT, response.getBody().jwt());

                final var authCaptor = ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
                verify(authManager).authenticate(authCaptor.capture());
                assertEquals(TEST_EMAIL, authCaptor.getValue().getPrincipal());
                assertEquals(TEST_PASSWORD, authCaptor.getValue().getCredentials());

                verify(userDetailsService).loadUserByUsername(TEST_EMAIL);
                verify(jwtUtils).generateToken(principal);
        }

        /**
         * Verifies that {@code authenticateUser} maps {@link BadCredentialsException}
         * to HTTP {@code 401 Unauthorized} and
         * stops before loading user details or issuing a token.
         */
        @Test
        @DisplayName("authenticateUser throws 401 on BadCredentialsException")
        void authenticateUserBadCredentials() {
                final var request = new AuthenticationRequest(TEST_EMAIL, "wrong");

                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenThrow(new BadCredentialsException("Bad credentials"));

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.authenticateUser(request));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verifyAuthenticationStopped();
        }

        /**
         * Verifies that {@code authenticateUser} maps {@link DisabledException} to HTTP
         * {@code 401 Unauthorized} and stops
         * before loading user details or issuing a token.
         */
        @Test
        @DisplayName("authenticateUser throws 401 on DisabledException")
        void authenticateUserDisabled() {
                final var request = new AuthenticationRequest(TEST_EMAIL, TEST_PASSWORD);

                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenThrow(new DisabledException("Account disabled"));

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.authenticateUser(request));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verifyAuthenticationStopped();
        }

        /**
         * Verifies that {@code authenticateUser} maps {@link LockedException} to HTTP
         * {@code 423 Locked} and stops before
         * loading user details or issuing a token.
         */
        @Test
        @DisplayName("authenticateUser throws 423 on LockedException")
        void authenticateUserLocked() {
                final var request = new AuthenticationRequest(TEST_EMAIL, TEST_PASSWORD);

                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenThrow(new LockedException("Account locked"));

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.authenticateUser(request));

                assertEquals(HttpStatus.LOCKED, ex.getStatusCode());
                verifyAuthenticationStopped();
        }

        /**
         * Verifies that {@code authenticateUser} returns HTTP {@code 401 Unauthorized}
         * when
         * {@code userDetailsService.loadUserByUsername} throws
         * {@link UsernameNotFoundException} and does not generate a
         * JWT token.
         */
        @Test
        @DisplayName("authenticateUser throws 401 on UsernameNotFoundException")
        void authenticateUserNotFound() {
                final var request = new AuthenticationRequest(TEST_EMAIL, TEST_PASSWORD);

                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenReturn(mock(org.springframework.security.core.Authentication.class));
                when(userDetailsService.loadUserByUsername(TEST_EMAIL))
                                .thenThrow(new UsernameNotFoundException("Not found"));

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.authenticateUser(request));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verify(jwtUtils, never()).generateToken(any());
        }

        /**
         * Verifies that authentication stopped before loading user details or issuing a
         * JWT token.
         */
        private void verifyAuthenticationStopped() {
                verify(userDetailsService, never()).loadUserByUsername(any());
                verify(jwtUtils, never()).generateToken(any());
        }

        // -------------------------------------------------------------------------
        // Registration
        // -------------------------------------------------------------------------

        /**
         * Verifies that {@code registerUser} persists the mapped registration DTO,
         * assigns the default candidate role,
         * sends the welcome email, and returns HTTP {@code 201 Created} with the mapped
         * response form.
         *
         * @throws Exception if stubbing, static mocking, or controller invocation fails
         */
        @Test
        @DisplayName("registerUser creates user, assigns default role, sends email, and returns 201")
        void registerUserSuccess() throws Exception {
                final var form = buildSignUpForm();
                final var createdEntity = mock(PersistentUserEntity.class);
                final var expectedResponse = mock(SignUpResponseForm.class);
                when(organizationNotificationEmailService.getAll()).thenReturn(List.of());

                when(roleService.changeUserRoles(eq(TEST_EMAIL), any())).thenReturn(createdEntity);
                doNothing().when(emailService).sendSignUp(eq(TEST_EMAIL), eq(TEST_FIRST_NAME), any());

                try (MockedStatic<SignUpResponseForm> mockedStatic = mockStatic(SignUpResponseForm.class)) {
                        mockedStatic.when(() -> SignUpResponseForm.fromEntity(createdEntity))
                                        .thenReturn(expectedResponse);

                        final ResponseEntity<SignUpResponseForm> response = authController.registerUser(form);

                        assertEquals(HttpStatus.CREATED, response.getStatusCode());
                        assertEquals(expectedResponse, response.getBody());
                }

                final var dtoCaptor = ArgumentCaptor.forClass(UserRegistrationDetailsDto.class);
                verify(userService).add(dtoCaptor.capture());

                final var dto = dtoCaptor.getValue();
                assertEquals(TEST_EMAIL, dto.email());
                assertEquals(TEST_DNI, dto.dni());
                assertEquals(TEST_FIRST_NAME, dto.name());
                assertEquals(TEST_LAST_NAME_1, dto.firstSurname());
                assertEquals(TEST_LAST_NAME_2, dto.secondSurname());
                assertEquals(LocalDate.of(TEST_BIRTH_YEAR, TEST_BIRTH_MONTH, TEST_BIRTH_DAY), dto.birthDate());
                assertEquals(TEST_GENDER, dto.gender());
                assertEquals(TEST_PASSWORD, dto.password());
                assertEquals(UserType.SOCIO_NUMERO, dto.kindMember());

                verify(roleService).changeUserRoles(
                                eq(TEST_EMAIL),
                                eq(List.of(UserRoleName.ROLE_CANDIDATO_SOCIO)));

                verify(emailService).sendSignUp(
                                eq(TEST_EMAIL),
                                eq(TEST_FIRST_NAME),
                                eq("Te damos la bienvenida a Círculo Xadrez Narón."));
        }

        /**
         * Verifies that {@code registerUser} translates a {@link UserServiceException}
         * during user creation into HTTP
         * {@code 400 Bad Request} without assigning roles or sending email.
         *
         * @throws Exception if stubbing or controller invocation fails
         */
        @Test
        @DisplayName("registerUser throws 400 on UserServiceException")
        void registerUserServiceException() throws Exception {
                final var form = buildSignUpForm();

                doThrow(new UserServiceException("Duplicate user"))
                                .when(userService).add(any());

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.registerUser(form));

                assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
                verify(roleService, never()).changeUserRoles(any(), any());
                verify(emailService, never()).sendSignUp(any(), any(), any());
        }

        /**
         * Verifies that {@code registerUser} translates a {@link UserServiceException}
         * during role assignment into HTTP
         * {@code 400 Bad Request} after adding the user and without sending email.
         *
         * @throws Exception if stubbing or controller invocation fails
         */
        @Test
        @DisplayName("registerUser throws 400 when role assignment fails")
        void registerUserRoleAssignmentException() throws Exception {
                final var form = buildSignUpForm();

                when(roleService.changeUserRoles(eq(TEST_EMAIL), any()))
                                .thenThrow(new UserServiceException("Role assignment failed"));

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.registerUser(form));

                assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
                verify(userService).add(any());
                verify(roleService).changeUserRoles(eq(TEST_EMAIL), any());
                verify(emailService, never()).sendSignUp(any(), any(), any());
        }

        /**
         * Verifies that {@code registerUser} translates a {@link MessagingException}
         * from the email service into HTTP
         * {@code 500 Internal Server Error} after persisting the user and assigning the
         * default role.
         *
         * @throws Exception if stubbing, static mocking, or controller invocation fails
         */
        @Test
        @DisplayName("registerUser throws 500 on MessagingException")
        void registerUserMessagingException() throws Exception {
                final var form = buildSignUpForm();
                final var createdEntity = mock(PersistentUserEntity.class);
                final var expectedResponse = mock(SignUpResponseForm.class);

                when(roleService.changeUserRoles(eq(TEST_EMAIL), any())).thenReturn(createdEntity);
                doThrow(new MessagingException("SMTP failure"))
                                .when(emailService).sendSignUp(any(), any(), any());

                try (MockedStatic<SignUpResponseForm> mockedStatic = mockStatic(SignUpResponseForm.class)) {
                        mockedStatic.when(() -> SignUpResponseForm.fromEntity(createdEntity))
                                        .thenReturn(expectedResponse);

                        final ResponseStatusException ex = assertThrows(
                                        ResponseStatusException.class,
                                        () -> authController.registerUser(form));

                        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, ex.getStatusCode());
                }

                verify(userService).add(any());
                verify(roleService).changeUserRoles(eq(TEST_EMAIL), any());
                verify(emailService).sendSignUp(any(), any(), any());
        }

        // -------------------------------------------------------------------------
        // Unsubscription
        // -------------------------------------------------------------------------

        /**
         * Verifies that {@code unsubscribe} returns HTTP {@code 200 OK} with a
         * confirmation body and delegates to
         * {@code userService.unsubscribe} for an authenticated user.
         *
         * @throws Exception if controller invocation fails
         */
        @Test
        @DisplayName("unsubscribe returns 200 OK for authenticated user")
        void unsubscribeSuccess() throws Exception {
                setAuthenticatedUser(TEST_EMAIL);
                final var request = new UnsubscribeRequest(TEST_PASSWORD);

                final ResponseEntity<String> response = authController.unsubscribe(request);

                assertEquals(HttpStatus.OK, response.getStatusCode());
                assertEquals("Successfully unsubscribed", response.getBody());
                verify(userService).unsubscribe(TEST_EMAIL, TEST_PASSWORD);
        }

        /**
         * Verifies that {@code unsubscribe} translates a {@link UserServiceException}
         * into a
         * {@link ResponseStatusException} with HTTP {@code 400 Bad Request}.
         *
         * @throws Exception if stubbing or controller invocation fails
         */
        @Test
        @DisplayName("unsubscribe throws 400 on UserServiceException")
        void unsubscribeServiceException() throws Exception {
                setAuthenticatedUser(TEST_EMAIL);
                final var request = new UnsubscribeRequest("wrong");

                doThrow(new UserServiceException("Invalid password"))
                                .when(userService).unsubscribe(TEST_EMAIL, "wrong");

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.unsubscribe(request));

                assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
                verify(userService).unsubscribe(TEST_EMAIL, "wrong");
        }

        /**
         * Verifies that {@code unsubscribe} rejects requests with HTTP
         * {@code 401 Unauthorized} when no authentication is
         * present in the security context and does not invoke the service.
         *
         * @throws UserServiceException if verification declares the checked exception
         */
        @Test
        @DisplayName("unsubscribe throws 401 when authentication is missing")
        void unsubscribeMissingAuthentication() throws UserServiceException {
                final var request = new UnsubscribeRequest(TEST_PASSWORD);

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.unsubscribe(request));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verifyUnsubscribeNotInvoked();
        }

        /**
         * Verifies that {@code unsubscribe} rejects requests with HTTP
         * {@code 401 Unauthorized} when the security context
         * holds an {@link AnonymousAuthenticationToken} and does not invoke the
         * service.
         *
         * @throws UserServiceException if verification declares the checked exception
         */
        @Test
        @DisplayName("unsubscribe throws 401 when authentication is anonymous")
        void unsubscribeAnonymousAuthentication() throws UserServiceException {
                final var anonymous = new AnonymousAuthenticationToken(
                                "key",
                                "anonymousUser",
                                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                                "ROLE_ANONYMOUS")));

                SecurityContextHolder.getContext().setAuthentication(anonymous);

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.unsubscribe(new UnsubscribeRequest(TEST_PASSWORD)));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verifyUnsubscribeNotInvoked();
        }

        /**
         * Verifies that unsubscribing fails with HTTP 401 Unauthorized when the current
         * {@link SecurityContextHolder}
         * authentication object is marked as not authenticated, ensuring that
         * {@code userService.unsubscribe} is never
         * invoked.
         *
         * @throws UserServiceException if an unexpected error occurs while verifying
         *                              service interactions
         */
        @Test
        @DisplayName("unsubscribe throws 401 when authentication is not authenticated")
        void unsubscribeNotAuthenticated() throws UserServiceException {
                final var auth = new UsernamePasswordAuthenticationToken(TEST_EMAIL, null);
                auth.setAuthenticated(false);
                SecurityContextHolder.getContext().setAuthentication(auth);

                final ResponseStatusException ex = assertThrows(
                                ResponseStatusException.class,
                                () -> authController.unsubscribe(new UnsubscribeRequest(TEST_PASSWORD)));

                assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
                verifyUnsubscribeNotInvoked();
        }

        /**
         * Verifies that {@code userService.unsubscribe} was never called with any
         * arguments.
         *
         * @throws UserServiceException if an unexpected error occurs while verifying
         *                              the mock invocation
         */
        private void verifyUnsubscribeNotInvoked() throws UserServiceException {
                verify(userService, never()).unsubscribe(any(), any());
        }

        /**
         * Configures the {@link SecurityContextHolder} with an authenticated user
         * holding the {@code ROLE_USER} authority.
         *
         * @param username the principal username to set in the security context
         */
        private static void setAuthenticatedUser(final String username) {
                final var auth = new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(
                                                "ROLE_USER")));

                SecurityContextHolder.getContext().setAuthentication(auth);
        }

        /**
         * Builds a valid {@link SignUpRequestForm} fixture for unit tests.
         *
         * @return a populated {@link SignUpRequestForm} instance representing a
         *         non-dependent member
         */
        private static SignUpRequestForm buildSignUpForm() {
                return new SignUpRequestForm(
                                TEST_DNI,
                                TEST_FIRST_NAME,
                                TEST_LAST_NAME_1,
                                TEST_LAST_NAME_2,
                                LocalDate.of(TEST_BIRTH_YEAR, TEST_BIRTH_MONTH, TEST_BIRTH_DAY),
                                TEST_GENDER,
                                TEST_PASSWORD,
                                TEST_EMAIL,
                                TEST_POSTAL_CODE,
                                TEST_DOOR,
                                TEST_BUILDING,
                                TEST_STREET,
                                TEST_CITY,
                                UserType.SOCIO_NUMERO,
                                TEST_MEMBER_NUMBER,
                                TEST_PROVINCE,
                                false,
                                null);
        }

}
