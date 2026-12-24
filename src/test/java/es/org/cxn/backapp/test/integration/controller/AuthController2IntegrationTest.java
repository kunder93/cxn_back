package es.org.cxn.backapp.test.integration.controller;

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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import es.org.cxn.backapp.controller.AuthController;
import es.org.cxn.backapp.model.UserRoleName;
import es.org.cxn.backapp.model.form.requests.AuthenticationRequest;
import es.org.cxn.backapp.model.form.requests.SignUpRequestForm;
import es.org.cxn.backapp.model.form.requests.UnsubscribeRequest;
import es.org.cxn.backapp.model.form.responses.user.auth.SignUpResponseForm;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;
import es.org.cxn.backapp.model.persistence.user.UserType;
import es.org.cxn.backapp.security.DefaultJwtUtils;
import es.org.cxn.backapp.security.MyPrincipalUser;
import es.org.cxn.backapp.service.OrganizationNotificationEmailService;
import es.org.cxn.backapp.service.RoleService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.exceptions.UserServiceException;
import es.org.cxn.backapp.service.impl.DefaultEmailService;
import jakarta.mail.MessagingException;

/**
 * MVC integration tests for {@link AuthController}.
 *
 * <p>
 * Verifies HTTP route bindings, request body deserialization, Bean Validation
 * constraints, security context handling,
 * and status code mapping.
 * </p>
 */
@WebMvcTest(controllers = AuthController.class)
class AuthController2IntegrationTest {
        /** Endpoint path for user authentication. */
        private static final String SIGN_IN_URL = "/api/auth/signinn";

        /** Endpoint path for user registration. */
        private static final String SIGN_UP_URL = "/api/auth/signup";

        /** Endpoint path for authenticated user unsubscription. */
        private static final String UNSUBSCRIBE_URL = "/api/auth/unsubscribe";

        /** Email address fixture used across authentication and registration tests. */
        private static final String TEST_EMAIL = "socio@cxn.org";

        /** Password fixture used across test scenarios. */
        private static final String TEST_PASSWORD = "SecretPassword123!";

        /** JWT token fixture returned by mocked token generation. */
        private static final String TEST_JWT = "signed-jwt-token";

        /** Default DNI used in the sign-up form fixture. */
        private static final String TEST_DNI = "12345678A";

        /** Default first name used in the sign-up form fixture. */
        private static final String TEST_FIRST_NAME = "Ana";

        /** Default first surname used in the sign-up form fixture. */
        private static final String TEST_LAST_NAME_1 = "Pérez";

        /** Default second surname used in the sign-up form fixture. */
        private static final String TEST_LAST_NAME_2 = "López";

        /** Default birth year used in the sign-up form fixture. */
        private static final int TEST_BIRTH_YEAR = 1995;

        /** Default birth month used in the sign-up form fixture. */
        private static final int TEST_BIRTH_MONTH = 5;

        /** Default birth day used in the sign-up form fixture. */
        private static final int TEST_BIRTH_DAY = 10;

        /** Default gender code used in the sign-up form fixture. */
        private static final String TEST_GENDER = "F";

        /** Default postal code used in the sign-up form fixture. */
        private static final String TEST_POSTAL_CODE = "15570";

        /** Default door number used in the sign-up form fixture. */
        private static final String TEST_DOOR = "1";

        /** Default building name used in the sign-up form fixture. */
        private static final String TEST_BUILDING = "Edificio Central";

        /** Default street name used in the sign-up form fixture. */
        private static final String TEST_STREET = "Calle Real";

        /** Default city name used in the sign-up form fixture. */
        private static final String TEST_CITY = "Narón";

        /** Default member number used in the sign-up form fixture. */
        private static final int TEST_MEMBER_NUMBER = 724;

        /** Default province name used in the sign-up form fixture. */
        private static final String TEST_PROVINCE = "A Coruña";

        /** MockMvc instance used to perform HTTP requests against the slice. */
        @Autowired
        private MockMvc mockMvc;

        /** Mocked user management service bean. */
        @MockitoBean
        private UserService userService;

        /** Mocked Spring Security authentication manager bean. */
        @MockitoBean
        private AuthenticationManager authManager;

        /** Mocked organization notification email service bean. */
        @MockitoBean
        private OrganizationNotificationEmailService organizationNotificationEmailService;

        /** Mocked user details service bean. */
        @MockitoBean
        private UserDetailsService userDetailsService;

        /** Mocked email delivery service bean. */
        @MockitoBean
        private DefaultEmailService emailService;

        /** Mocked JWT utility bean. */
        @MockitoBean
        private DefaultJwtUtils jwtUtils;

        /** Mocked role management service bean. */
        @MockitoBean
        private RoleService roleService;

        /** Jackson mapper used to serialize request payloads. */
        private final ObjectMapper objectMapper = JsonMapper.builder()
                        .addModule(new JavaTimeModule())
                        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                        .build();

        /**
         * Creates a new {@link AuthController2IntegrationTest} test instance.
         */
        AuthController2IntegrationTest() {
        }

        /**
         * Verifies that {@code POST /api/auth/signinn} authenticates valid credentials
         * and returns HTTP {@code 200 OK}
         * with the serialized JWT token.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @DisplayName("POST /api/auth/signinn returns 200 OK with JWT token")
        void signInReturnsJwt() throws Exception {
                final var request = new AuthenticationRequest(TEST_EMAIL, TEST_PASSWORD);
                final var principal = mock(MyPrincipalUser.class);

                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenReturn(mock(Authentication.class));
                when(userDetailsService.loadUserByUsername(TEST_EMAIL)).thenReturn(principal);
                when(jwtUtils.generateToken(principal)).thenReturn(TEST_JWT);

                mockMvc.perform(post(SIGN_IN_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.jwt").value(TEST_JWT));
        }

        /**
         * Verifies that {@code POST /api/auth/signinn} rejects malformed request
         * payloads with HTTP
         * {@code 400 Bad Request} without invoking {@code authManager.authenticate}.
         *
         * @throws Exception if performing the MockMvc request fails.
         */
        @Test
        @DisplayName("POST /api/auth/signinn returns 400 on invalid request body")
        void signInInvalidBody() throws Exception {
                mockMvc.perform(post(SIGN_IN_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":\"not-an-email\",\"password\":\"\"}"))
                                .andExpect(status().isBadRequest());

                verify(authManager, never()).authenticate(any());
        }

        /**
         * Verifies that {@code POST /api/auth/signinn} maps a
         * {@link BadCredentialsException} to HTTP
         * {@code 401 Unauthorized}.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @DisplayName("POST /api/auth/signinn returns 401 on invalid credentials")
        void signInBadCredentials() throws Exception {
                final var request = new AuthenticationRequest(TEST_EMAIL, "WrongPassword123");
                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenThrow(new BadCredentialsException("Bad credentials"));

                mockMvc.perform(post(SIGN_IN_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andDo(print())
                                .andExpect(status().isUnauthorized());
        }

        /**
         * Verifies that {@code POST /api/auth/signinn} maps a {@link LockedException}
         * to HTTP {@code 423 Locked}.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @DisplayName("POST /api/auth/signinn returns 423 on locked account")
        void signInLockedAccount() throws Exception {
                final var request = new AuthenticationRequest(TEST_EMAIL, TEST_PASSWORD);
                when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                                .thenThrow(new LockedException("Account locked"));

                mockMvc.perform(post(SIGN_IN_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isLocked());
        }

        /**
         * Verifies that {@code POST /api/auth/signup} creates the user, assigns
         * {@code ROLE_CANDIDATO_SOCIO}, sends the
         * welcome email, and returns HTTP {@code 201 Created}.
         *
         * @throws Exception if performing the MockMvc request, mocking static methods,
         *                   or serializing the payload
         *                   fails.
         */
        @Test
        @DisplayName("POST /api/auth/signup returns 201 CREATED for valid payload")
        void signUpSuccess() throws Exception {
                when(organizationNotificationEmailService.getAll()).thenReturn(List.of());
                final var form = validSignUpForm(false, null);
                final var createdEntity = mock(PersistentUserEntity.class);
                final var responseDto = mock(SignUpResponseForm.class);

                when(roleService.changeUserRoles(eq(TEST_EMAIL), any())).thenReturn(createdEntity);

                try (MockedStatic<SignUpResponseForm> mockedStatic = mockStatic(SignUpResponseForm.class)) {
                        mockedStatic.when(() -> SignUpResponseForm.fromEntity(createdEntity)).thenReturn(responseDto);

                        mockMvc.perform(post(SIGN_UP_URL)
                                        .with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(form)))
                                        .andExpect(status().isCreated());
                }

                verify(userService).add(any());
                verify(roleService).changeUserRoles(eq(TEST_EMAIL), eq(List.of(UserRoleName.ROLE_CANDIDATO_SOCIO)));
                verify(emailService).sendSignUp(eq(TEST_EMAIL), eq("Ana"),
                                eq("Te damos la bienvenida a Círculo Xadrez Narón."));
        }

        /**
         * Verifies that the {@code @AssertTrue} constraint on {@code SignUpRequestForm}
         * rejects dependent family
         * members without a non-blank sponsor name, returning HTTP
         * {@code 400 Bad Request} without invoking
         * {@code userService.add}.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @DisplayName("POST /api/auth/signup returns 400 when dependent member lacks sponsor")
        void signUpMissingSponsorForDependentMember() throws Exception {
                final var invalidForm = validSignUpForm(true, "   ");

                mockMvc.perform(post(SIGN_UP_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidForm)))
                                .andExpect(status().isBadRequest());

                verify(userService, never()).add(any());
        }

        /**
         * Verifies that {@code POST /api/auth/signup} maps a
         * {@link UserServiceException} thrown during registration to
         * HTTP {@code 400 Bad Request}.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @DisplayName("POST /api/auth/signup returns 400 on UserServiceException")
        void signUpServiceException() throws Exception {
                final var form = validSignUpForm(false, null);
                doThrow(new UserServiceException("Email already registered")).when(userService).add(any());

                mockMvc.perform(post(SIGN_UP_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(form)))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Verifies that {@code POST /api/auth/signup} maps a {@link MessagingException}
         * thrown while sending the
         * welcome email to HTTP {@code 500 Internal Server Error}.
         *
         * @throws Exception if performing the MockMvc request, mocking static methods,
         *                   or serializing the payload
         *                   fails.
         */
        @Test
        @DisplayName("POST /api/auth/signup returns 500 on MessagingException")
        void signUpMessagingException() throws Exception {
                when(organizationNotificationEmailService.getAll()).thenReturn(List.of());
                final var form = validSignUpForm(false, null);
                final var createdEntity = mock(PersistentUserEntity.class);
                final var responseDto = mock(SignUpResponseForm.class);

                when(roleService.changeUserRoles(eq(TEST_EMAIL), any())).thenReturn(createdEntity);
                doThrow(new MessagingException("SMTP error")).when(emailService).sendSignUp(any(), any(), any());

                try (MockedStatic<SignUpResponseForm> mockedStatic = mockStatic(SignUpResponseForm.class)) {
                        mockedStatic.when(() -> SignUpResponseForm.fromEntity(createdEntity)).thenReturn(responseDto);

                        mockMvc.perform(post(SIGN_UP_URL)
                                        .with(csrf())
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(form)))
                                        .andExpect(status().isInternalServerError());
                }
        }

        /**
         * Verifies that {@code PATCH /api/auth/unsubscribe} unsubscribes the
         * authenticated user and returns HTTP
         * {@code 200 OK}.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @WithMockUser(username = TEST_EMAIL)
        @DisplayName("PATCH /api/auth/unsubscribe returns 200 OK for authenticated user")
        void unsubscribeSuccess() throws Exception {
                final var request = new UnsubscribeRequest(TEST_PASSWORD);

                mockMvc.perform(patch(UNSUBSCRIBE_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isOk());

                verify(userService).unsubscribe(TEST_EMAIL, TEST_PASSWORD);
        }

        /**
         * Verifies that {@code PATCH /api/auth/unsubscribe} rejects anonymous users
         * with HTTP {@code 401 Unauthorized}
         * without invoking {@code userService.unsubscribe}.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @WithAnonymousUser
        @DisplayName("PATCH /api/auth/unsubscribe returns 401 for anonymous user")
        void unsubscribeAnonymous() throws Exception {
                final var request = new UnsubscribeRequest(TEST_PASSWORD);

                mockMvc.perform(patch(UNSUBSCRIBE_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isUnauthorized());

                verify(userService, never()).unsubscribe(any(), any());
        }

        /**
         * Verifies that {@code PATCH /api/auth/unsubscribe} maps a
         * {@link UserServiceException} thrown during
         * unsubscription to HTTP {@code 400 Bad Request}.
         *
         * @throws Exception if performing the MockMvc request or serializing the
         *                   payload fails.
         */
        @Test
        @WithMockUser(username = TEST_EMAIL, authorities = "ROLE_USER")
        @DisplayName("PATCH /api/auth/unsubscribe returns 400 on UserServiceException")
        void unsubscribeServiceException() throws Exception {
                final var request = new UnsubscribeRequest("wrong");
                doThrow(new UserServiceException("Invalid password"))
                                .when(userService).unsubscribe(TEST_EMAIL, "wrong");

                mockMvc.perform(patch(UNSUBSCRIBE_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Builds a valid {@link SignUpRequestForm} fixture for integration tests.
         *
         * @param dependentFamilyMember whether the user requests dependent family
         *                              member status
         * @param sponsorFullName       full name of the sponsor member when applying as
         *                              a dependent member
         * @return a populated {@link SignUpRequestForm} instance
         */
        private static SignUpRequestForm validSignUpForm(
                        final boolean dependentFamilyMember,
                        final String sponsorFullName) {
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
                                new SimpleGrantedAuthority("ROLE_USER") != null ? UserType.SOCIO_NUMERO : null,
                                TEST_MEMBER_NUMBER,
                                TEST_PROVINCE,
                                dependentFamilyMember,
                                sponsorFullName);
        }
}
