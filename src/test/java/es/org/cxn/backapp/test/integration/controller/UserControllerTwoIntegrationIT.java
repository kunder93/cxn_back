
package es.org.cxn.backapp.test.integration.controller;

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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import es.org.cxn.backapp.model.UserEntity;
import es.org.cxn.backapp.model.UserRoleName;
import es.org.cxn.backapp.model.form.requests.SignUpRequestForm;
import es.org.cxn.backapp.service.RoleService;
import es.org.cxn.backapp.service.UserProfileImageService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.exceptions.UserServiceException;
import es.org.cxn.backapp.test.utils.UsersControllerFactory;

/**
 * Integration tests for the user management endpoints in
 * {@code UserController}, covering member acceptance and
 * permanent user deletion across roles and authentication states.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerTwoIntegrationIT {

        /**
         * Email address of the seeded administrator account used for authentication.
         */
        private static final String ADMIN_EMAIL = "santi@santi.es";

        /** Password for the seeded administrator account. */
        private static final String ADMIN_PASSWORD = "123123";

        /** Default DNI used in test requests and candidate fixtures. */
        private static final String USER_DNI = "12345678Z";

        /** Email address used for non-existent user scenarios. */
        private static final String USER_EMAIL = "usuario-inexistente@test.es";

        /** Default birth date for candidate test fixtures. */
        private static final LocalDate CANDIDATE_BIRTH_DATE = LocalDate.of(1990, 1, 1);

        /** Default municipality code used in candidate test fixtures. */
        private static final int CANDIDATE_MUNICIPALITY_CODE = 724;

        /** Default password used for candidate test fixtures. */
        private static final String CANDIDATE_PASSWORD = "123123";

        /** Default gender used in candidate test fixtures. */
        private static final String CANDIDATE_GENDER = "Masculino";

        /** Default city used in candidate test fixtures. */
        private static final String CANDIDATE_CITY = "A Coruña";

        /**
         * MockMvc client for performing HTTP requests against the application context.
         */
        @Autowired
        private MockMvc mockMvc;

        /** Service for managing user role assignments during test setup. */
        @Autowired
        private RoleService roleService;

        /** Service for querying and verifying persisted user entities. */
        @Autowired
        private UserService userService;

        /** Mocked profile image service to isolate controller integration tests. */
        @MockitoBean
        private UserProfileImageService userProfileImageService;

        /**
         * Creates a new {@link UserControllerTwoIntegrationIT} test instance.
         */
        UserControllerTwoIntegrationIT() {
        }

        /**
         * Authenticates the initial user after assigning the requested role.
         *
         * @param role the role to assign to the initial user.
         * @return the JWT authentication token.
         * @throws Exception if authentication fails.
         */
        private String authenticateAs(final UserRoleName role) throws Exception {
                roleService.changeUserRoles(ADMIN_EMAIL, List.of(UserRoleName.ROLE_ADMIN));

                if (role != UserRoleName.ROLE_ADMIN) {
                        roleService.changeUserRoles(ADMIN_EMAIL, List.of(role));
                }

                final String loginRequest = """
                                {
                                    "email": "%s",
                                    "password": "%s"
                                }
                                """.formatted(ADMIN_EMAIL, ADMIN_PASSWORD);

                final MvcResult result = mockMvc.perform(post("/api/auth/signinn")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginRequest))
                                .andExpect(status().isOk())
                                .andReturn();

                return JsonPath.read(result.getResponse().getContentAsString(), "$.jwt");
        }

        /**
         * Creates a valid candidate registration form.
         *
         * @param dni   candidate DNI.
         * @param email candidate email.
         * @return candidate registration form.
         */
        private SignUpRequestForm createCandidate(final String dni, final String email) {
                return new SignUpRequestForm(
                                dni,
                                "Usuario",
                                "Apellido",
                                "Prueba",
                                CANDIDATE_BIRTH_DATE,
                                CANDIDATE_GENDER,
                                CANDIDATE_PASSWORD,
                                email,
                                "15001",
                                "1",
                                "Edificio de prueba",
                                "Calle de prueba",
                                CANDIDATE_CITY,
                                null,
                                CANDIDATE_MUNICIPALITY_CODE,
                                CANDIDATE_CITY,
                                false,
                                null);
        }

        /**
         * Registers a candidate through the real signup endpoint.
         *
         * @param candidate candidate registration form.
         * @throws Exception if registration fails.
         */
        private void registerCandidate(final SignUpRequestForm candidate) throws Exception {
                mockMvc.perform(post("/api/auth/signup")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(UsersControllerFactory.GSON.toJson(candidate)))
                                .andExpect(status().isCreated());
        }

        // -------------------------------------------------------------------------
        // acceptUserAsMember
        // -------------------------------------------------------------------------
        /**
         * Verifies that an admin user can accept a registered candidate as a member,
         * returning HTTP 200 OK and
         * assigning only the {@code ROLE_SOCIO} role.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        @Transactional
        void testAcceptUserAsMemberAsAdmin() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_ADMIN);
                final SignUpRequestForm candidate = createCandidate(
                                USER_DNI, "candidato-admin@test.es");

                registerCandidate(candidate);

                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", candidate.dni())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk());

                final UserEntity acceptedUser = userService.findByDni(candidate.dni());

                assertThat(acceptedUser.getRoles())
                                .extracting("name")
                                .containsExactly(UserRoleName.ROLE_SOCIO);
        }

        /**
         * Verifies that a president user can accept a registered candidate as a member,
         * returning HTTP 200 OK and
         * assigning only the {@code ROLE_SOCIO} role.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        @Transactional
        void testAcceptUserAsMemberAsPresident() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_PRESIDENTE);
                final SignUpRequestForm candidate = createCandidate(
                                "00000003A", "candidato-presidente@test.es");

                registerCandidate(candidate);

                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", candidate.dni())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk());

                final UserEntity acceptedUser = userService.findByDni(candidate.dni());

                assertThat(acceptedUser.getRoles())
                                .extracting("name")
                                .containsExactly(UserRoleName.ROLE_SOCIO);
        }

        /**
         * Verifies that attempting to accept a user who already holds
         * {@code ROLE_SOCIO} as a member is rejected with
         * HTTP 400 Bad Request.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testAcceptUserAsMemberAlreadySocio() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_ADMIN);
                final SignUpRequestForm candidate = createCandidate(
                                "00000004G", "candidato-ya-socio@test.es");

                registerCandidate(candidate);

                roleService.changeUserRoles(
                                candidate.email(), List.of(UserRoleName.ROLE_SOCIO));

                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", candidate.dni())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Verifies that attempting to accept a non-existent user as a member returns
         * HTTP 400 Bad Request.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testAcceptUserAsMemberNotFound() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_ADMIN);

                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", USER_DNI)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Verifies that a user with {@code ROLE_SOCIO} is forbidden from accepting a
         * candidate as a member, receiving
         * HTTP 403 Forbidden.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testAcceptUserAsMemberAsSocioForbidden() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_SOCIO);

                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", USER_DNI)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isForbidden());
        }

        /**
         * Verifies that a user with {@code ROLE_SECRETARIO} is forbidden from accepting
         * a candidate as a member,
         * receiving HTTP 403 Forbidden.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testAcceptUserAsMemberAsSecretaryForbidden() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_SECRETARIO);

                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", USER_DNI)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isForbidden());
        }

        /**
         * Verifies that a user with {@code ROLE_VOCAL} is forbidden from accepting a
         * candidate as a member,
         * receiving HTTP 403 Forbidden.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testAcceptUserAsMemberAsTreasurerForbidden() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_VOCAL);

                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", USER_DNI)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isForbidden());
        }

        /**
         * Verifies that an unauthenticated request to accept a candidate as a member is
         * rejected with HTTP 401
         * Unauthorized.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testAcceptUserAsMemberWithoutAuthentication() throws Exception {
                mockMvc.perform(patch("/api/user/acceptAsMember/{userDni}", USER_DNI))
                                .andExpect(status().isUnauthorized());
        }

        // -------------------------------------------------------------------------
        // deleteUserPermantly
        // -------------------------------------------------------------------------

        /**
         * Verifies that an admin user can permanently delete a registered user,
         * returning HTTP 200 OK with a
         * confirmation message and removing the user so subsequent lookups throw
         * {@link UserServiceException}.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testDeleteUserAsAdmin() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_ADMIN);
                final SignUpRequestForm candidate = createCandidate(
                                "00000005M", "candidato-eliminar-admin@test.es");

                registerCandidate(candidate);

                mockMvc.perform(delete("/api/user/{userEmail}", candidate.email())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(content().string(
                                                "User with email " + candidate.email()
                                                                + " has been permanently deleted."));

                assertThatThrownBy(() -> userService.findByEmail(candidate.email()))
                                .isInstanceOf(UserServiceException.class);
        }

        /**
         * Verifies that a president user can permanently delete a registered user,
         * returning HTTP 200 OK and removing
         * the user so subsequent lookups throw {@link UserServiceException}.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testDeleteUserAsPresident() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_PRESIDENTE);
                final SignUpRequestForm candidate = createCandidate(
                                "00000006Y", "candidato-eliminar-presidente@test.es");

                registerCandidate(candidate);

                mockMvc.perform(delete("/api/user/{userEmail}", candidate.email())
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk());

                assertThatThrownBy(() -> userService.findByEmail(candidate.email()))
                                .isInstanceOf(UserServiceException.class);
        }

        /**
         * Verifies that attempting to permanently delete a non-existent user returns
         * HTTP 404 Not Found.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testDeleteUserNotFound() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_ADMIN);

                mockMvc.perform(delete("/api/user/{userEmail}", USER_EMAIL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isNotFound());
        }

        /**
         * Verifies that a user with {@code ROLE_SOCIO} is forbidden from deleting a
         * user account, receiving HTTP 403
         * Forbidden.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testDeleteUserAsSocioForbidden() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_SOCIO);

                mockMvc.perform(delete("/api/user/{userEmail}", USER_EMAIL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isForbidden());
        }

        /**
         * Verifies that a user with {@code ROLE_SECRETARIO} is forbidden from deleting
         * a user account, receiving HTTP
         * 403 Forbidden.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testDeleteUserAsSecretaryForbidden() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_SECRETARIO);

                mockMvc.perform(delete("/api/user/{userEmail}", USER_EMAIL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isForbidden());
        }

        /**
         * Verifies that a user with {@code ROLE_VOCAL} is forbidden from deleting a
         * user account, receiving HTTP 403
         * Forbidden.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testDeleteUserAsTreasurerForbidden() throws Exception {
                final String token = authenticateAs(UserRoleName.ROLE_VOCAL);

                mockMvc.perform(delete("/api/user/{userEmail}", USER_EMAIL)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isForbidden());
        }

        /**
         * Verifies that an unauthenticated request to delete a user account is rejected
         * with HTTP 401 Unauthorized.
         *
         * @throws Exception if an error occurs while performing the MockMvc request
         */
        @Test
        void testDeleteUserWithoutAuthentication() throws Exception {
                mockMvc.perform(delete("/api/user/{userEmail}", USER_EMAIL))
                                .andExpect(status().isUnauthorized());
        }

}
