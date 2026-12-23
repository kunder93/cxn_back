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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.util.List;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import es.org.cxn.backapp.model.form.requests.AuthenticationRequest;
import es.org.cxn.backapp.model.form.requests.SignUpRequestForm;
import es.org.cxn.backapp.model.form.responses.user.UserDataResponse;
import es.org.cxn.backapp.model.form.responses.user.UserListDataResponse;
import es.org.cxn.backapp.model.form.responses.user.auth.AuthenticationResponse;
import es.org.cxn.backapp.service.impl.DefaultEmailService;
import es.org.cxn.backapp.service.impl.storage.DefaultImageStorageService;
import es.org.cxn.backapp.test.utils.UsersControllerFactory;

/**
 * Integration tests for permanent user deletion endpoints.
 *
 * <p>
 * Boots the Spring Boot application context with {@link MockMvc} and verifies administrator authentication, listing
 * users before and after deletion, removing an existing user, and handling non-existent user deletion requests.
 * </p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class DeletePermanentlyUserIT {
        /**
         * URL endpoint for user registration (sign-up). This static final string represents the URL used to create a
         * new user account.
         */
        private static final String SIGN_UP_URL = "/api/auth/signup";

        /**
         * URL endpoint for user sign-in. This static final string represents the URL used for user authentication and
         * generating JWT tokens.
         */
        private static final String SIGN_IN_URL = "/api/auth/signinn";

        /**
         * URL endpoint for delete users with delete method.
         */
        private static final String ENDPOINT_USER_URL = "/api/user";

        /** Expected user count after registering the new member (initial users plus one). */
        private static final int EXPECTED_USERS_BEFORE_DELETE = 4;

        /** Expected user count after deleting the registered member. */
        private static final int EXPECTED_USERS_AFTER_DELETE = 3;

        /**
         * Gson instance for serializing and deserializing JSON objects during tests.
         *
         * <p>
         * This is particularly useful for converting Java objects to their JSON representation when sending HTTP
         * requests, and for parsing JSON responses received from the controllers back into Java objects.
         * </p>
         *
         */
        private static Gson gson;

        /**
         * Mocked image storage service.
         */
        @MockitoBean
        private DefaultImageStorageService imageStorageService;

        /**
         * The email service mocked implementation.
         */
        @MockitoBean
        private DefaultEmailService defaultEmailService;

        /**
         * Mocked mail sender.
         */
        @MockitoBean
        private JavaMailSender javaMailSender;

        /**
         * Mime message.
         */
        private MimeMessage mimeMessage = new MimeMessage((Session) null);

        /**
         * Used to simulate HTTP requests and perform assertions on the results within the test cases.
         *
         * <p>
         * It allows the tests to be run in a way that simulates sending requests to the application's controllers
         * without needing to start a full HTTP server.
         * </p>
         */
        @Autowired
        private MockMvc mockMvc;

        /**
         * Default constructor for the integration test class.
         */
        DeletePermanentlyUserIT() {
                super();
        }

        /**
         * Initializes shared test utilities before any test methods execute.
         */
        @BeforeAll
        static void initializeTest() {
                gson = UsersControllerFactory.GSON;

        }

        /**
         * Registers test mail properties in the Spring environment.
         *
         * @param registry the dynamic property registry used during test startup
         */
        @DynamicPropertySource
        static void setProperties(final DynamicPropertyRegistry registry) {
                registry.add("spring.mail.host", () -> "localhost");
                registry.add("spring.mail.port", () -> "1025");
                registry.add("spring.mail.username", () -> "test@example.com");
                registry.add("spring.mail.password", () -> "testpassword");
        }

        /**
         * Authenticates a user with the given credentials and returns the JWT token.
         *
         * @param email    the user's email address
         * @param password the user's raw password
         * @return the JWT token issued by the authentication endpoint
         * @throws Exception if performing the sign-in request or parsing the response fails
         */
        private String authenticateAndGetToken(final String email, final String password) throws Exception {
                var authRequest = new AuthenticationRequest(email, password);
                var authRequestJson = gson.toJson(authRequest);

                var response = mockMvc
                                .perform(post(SIGN_IN_URL).contentType(MediaType.APPLICATION_JSON)
                                                .content(authRequestJson))
                                .andExpect(MockMvcResultMatchers.status().isOk()).andReturn().getResponse()
                                .getContentAsString();

                var authResponse = gson.fromJson(response, AuthenticationResponse.class);
                return authResponse.jwt();
        }

        /**
         * Verifies that an administrator can register a user, list all users, delete the created user permanently, and
         * observe the updated user list.
         *
         * @throws Exception if performing the MockMvc requests or parsing JSON fails
         */
        @Test
        @Transactional
        void testDeleteCreatedUser() throws Exception {
                final var memberRequest = UsersControllerFactory.getSignUpRequestFormUserA();
                registerUser(memberRequest);

                final var adminEmail = "santi@santi.es";
                final var adminPswrd = "123123";
                final var adminToken = authenticateAndGetToken(adminEmail, adminPswrd);

                final var usersBeforeDelete = fetchAllUsers(adminToken);
                Assertions.assertEquals(
                                EXPECTED_USERS_BEFORE_DELETE,
                                usersBeforeDelete.size(),
                                "List should contain three users before deletion.");
                Assertions.assertNotEquals(
                                usersBeforeDelete.getFirst(),
                                usersBeforeDelete.getLast(),
                                "First and last users in the list should differ.");

                deleteUserByEmail(adminToken, memberRequest.email());

                final var usersAfterDelete = fetchAllUsers(adminToken);
                Assertions.assertEquals(
                                EXPECTED_USERS_AFTER_DELETE,
                                usersAfterDelete.size(),
                                "List should contain two users after deletion.");
        }

        /**
         * Registers a user via the sign-up endpoint and verifies an HTTP 201 Created response.
         *
         * @param memberRequest the sign-up form data
         * @throws Exception if performing the request fails
         */
        private void registerUser(final SignUpRequestForm memberRequest) throws Exception {
                final var memberRequestJson = gson.toJson(memberRequest);
                when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
                mockMvc.perform(post(SIGN_UP_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(memberRequestJson))
                                .andExpect(MockMvcResultMatchers.status().isCreated());
        }

        /**
         * Retrieves all users using the administrator's bearer token.
         *
         * @param adminToken the JWT bearer token for authentication
         * @return the list of user data responses returned by the endpoint
         * @throws Exception if performing the request or parsing JSON fails
         */
        private List<UserDataResponse> fetchAllUsers(final String adminToken) throws Exception {
                final var responseBody = mockMvc.perform(get(ENDPOINT_USER_URL + "/getAll")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(MockMvcResultMatchers.status().isOk())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();
                final var response = gson.fromJson(responseBody, UserListDataResponse.class);
                return response.usersList();
        }

        /**
         * Deletes a user by email using the administrator's bearer token.
         *
         * @param adminToken the JWT bearer token for authentication
         * @param email      the email of the user to delete
         * @throws Exception if performing the request fails
         */
        private void deleteUserByEmail(final String adminToken, final String email) throws Exception {
                mockMvc.perform(delete(ENDPOINT_USER_URL + "/" + email)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(MockMvcResultMatchers.status().isOk());
        }

        /**
         * Verifies that attempting to delete a user that does not exist returns {@code 404 Not Found}.
         *
         * @throws Exception if authenticating or performing the delete request fails
         */
        @Test
        @Transactional
        @WithMockUser(username = "santi@santi.es", roles = { "ADMIN" })
        void testDeleteNotExistentUserBadRequest() throws Exception {
                final var adminEmail = "santi@santi.es";
                final var adminPswrd = "123123";

                var notExistingMemberRequest = UsersControllerFactory.getSignUpRequestFormUserA();

                // Perform delete from initial admin user.

                final var adminUserJwtToken = authenticateAndGetToken(adminEmail, adminPswrd);

                // admin perform delete of created user.
                mockMvc.perform(delete(ENDPOINT_USER_URL + "/" + notExistingMemberRequest.email())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminUserJwtToken)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(MockMvcResultMatchers.status().isNotFound());

        }
}
