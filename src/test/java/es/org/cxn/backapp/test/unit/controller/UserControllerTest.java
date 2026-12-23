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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import es.org.cxn.backapp.controller.entity.UserController;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;
import es.org.cxn.backapp.model.persistence.user.UserProfile;
import es.org.cxn.backapp.service.UserProfileImageService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.dto.UserServiceUpdateDto;
import es.org.cxn.backapp.service.exceptions.UserServiceException;
import es.org.cxn.backapp.service.impl.DefaultUserService;

/**
 * Unit test class for {@link UserController}. This class tests the behavior of the delete user endpoint in the
 * UserController class.
 */
@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

        /**
         * JSON payload representing an invalid user update request with a malformed birth date.
         */
        private static final String INVALID_USER_JSON = "{\"name\":\"John\",\"firstSurname\":\"Doe\","
                        + "\"secondSurname\":\"Smith\",\"birthDate\":\"invalid-date\",\"gender\":\"M\"}";

        /**
         * The {@link MockMvc} instance used for performing HTTP requests and verifying the responses.
         * <p>
         * {@link MockMvc} is an essential part of Spring's testing framework. It allows you to perform mock HTTP
         * requests and check the results without needing to spin up a full server.
         * </p>
         */
        @Autowired
        private MockMvc mockMvc;

        /**
         * The {@link UserService} mock bean used to simulate the behavior of the user service in tests.
         * <p>
         * This field is annotated with {@link MockitoBean}, which creates a mock implementation of {@link UserService}
         * that can be injected into the controller being tested. It allows us to simulate interactions with the service
         * layer, such as calling the delete method, without invoking real logic.
         * </p>
         */
        @MockitoBean
        private UserService userService;

        /**
         * Mocked {@link UserDetailsService} required by security filters in the {@code @WebMvcTest} slice when service
         * beans are not loaded.
         */
        @MockitoBean
        private UserDetailsService userDetailsService;

        /**
         * Mock user profile image service for build userController.
         */
        @MockitoBean
        private UserProfileImageService userProfileImageService;

        /**
         * Default constructor for the integration test class.
         */
        UserControllerTest() {
                // Default constructor
        }

        /**
         * Test case to verify the successful deletion of a user when the user exists.
         *
         * <p>
         * This test mocks the delete operation to perform successfully. It then ensures that the response status is 200
         * OK and that the correct success message is returned.
         * </p>
         *
         * @throws Exception if the mockMvc request fails
         */
        @Test
        @DisplayName("Should permanently delete a user when user exists")
        @WithMockUser
        void deleteUserUserExistsReturnsSuccessMessage() throws Exception {
                // Arrange
                String userEmail = "testuser@example.com";
                doNothing().when(userService).delete(userEmail);

                // Act & Assert
                mockMvc.perform(delete("/api/user/{userEmail}", userEmail)).andExpect(status().isOk())
                                .andExpect(content().string(
                                                "User with email " + userEmail + " has been permanently deleted."));

                // Verify that the delete method was called
                verify(userService).delete(userEmail);
        }

        /**
         * Test case to verify the behavior when attempting to delete a non-existent user.
         *
         * <p>
         * This test mocks the delete operation to throw a {@link UserServiceException} with a message indicating that
         * the user was not found. It then ensures that the response status is 404 Not Found and that the correct error
         * message is returned.
         * </p>
         *
         * @throws Exception if the mockMvc request fails
         */
        @Test
        @DisplayName("Should return 404 when attempting to delete non-existent user")
        @WithMockUser
        void deleteUserUserNotFoundReturns404() throws Exception {
                // Arrange
                String userEmail = "nonexistent@example.com";
                doThrow(new UserServiceException(DefaultUserService.USER_NOT_FOUND_MESSAGE)).when(userService)
                                .delete(userEmail);

                // Act & Assert
                mockMvc.perform(delete("/api/user/{userEmail}", userEmail)).andExpect(status().isNotFound())
                                // Adjust content check to match JSON response
                                .andExpect(jsonPath("$.content").value("404 NOT_FOUND \"User not found.\""))
                                .andExpect(jsonPath("$.status").value("failure"));
        }

        /**
         * Verifies that {@code POST /api/user} returns HTTP 400 Bad Request when invalid request payload data is
         * submitted.
         *
         * @throws Exception if performing or asserting the MockMvc request fails
         */
        @Test
        @DisplayName("Should return 400 when invalid data is provided")
        @WithMockUser
        void updateUserDataInvalidDataReturnsBadRequest() throws Exception {
                mockMvc.perform(post("/api/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(INVALID_USER_JSON))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Verifies that {@code POST /api/user} returns HTTP 400 Bad Request and an error payload when
         * {@link UserService#update} throws a {@link UserServiceException}.
         *
         * @throws Exception if performing or asserting the MockMvc request fails
         */
        @Test
        @DisplayName("Should return 400 when user update fails due to service exception")
        @WithMockUser
        void updateUserDataServiceExceptionReturnsBadRequest() throws Exception {
                final String endpoint = "/api/user";
                final String expectedErrorJson
                                = "{\"content\":\"400 BAD_REQUEST \\\"User update failed\\\"\",\"status\":\"failure\"}";

                // Arrange
                // Mock the service to throw an exception when the update method is called
                when(userService.update(any(UserServiceUpdateDto.class), anyString()))
                                .thenThrow(new UserServiceException("User update failed"));

                final var jsonContent = "{\"name\":\"John\",\"firstSurname\":\"Doe\","
                                + "\"secondSurname\":\"Smith\",\"birthDate\":\"2000-01-01\",\"gender\":\"M\"}";

                // Act & Assert
                mockMvc.perform(post(endpoint)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonContent))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().json(expectedErrorJson));

                // Verify that the update method was called
                verify(userService).update(any(UserServiceUpdateDto.class), anyString());
        }

        /**
         * Verifies that {@code POST /api/user} returns HTTP 200 OK, updates the profile via {@link UserService#update},
         * and returns the serialized user profile when valid data is provided.
         *
         * @throws Exception if performing or asserting the MockMvc request fails
         */
        @Test
        @DisplayName("Should update user data successfully when valid data is provided")
        @WithMockUser
        void updateUserDataValidDataReturnsSuccess() throws Exception {
                // Arrange
                final String userName = "testuser@example.com";
                final String name = "John";
                final String firstSurname = "Doe";
                final String secondSurname = "Smith";
                final String gender = "M";
                final LocalDate birthDate = LocalDate.of(2000, 1, 1);

                final PersistentUserEntity userEntity = new PersistentUserEntity();
                userEntity.setEmail(userName);

                final UserProfile profile = new UserProfile();
                profile.setName(name);
                profile.setFirstSurname(firstSurname);
                profile.setSecondSurname(secondSurname);
                profile.setBirthDate(birthDate);
                profile.setGender(gender);
                userEntity.setProfile(profile);

                when(userService.update(any(UserServiceUpdateDto.class), anyString()))
                                .thenReturn(userEntity);

                final String jsonContent = """
                                {
                                    "name": "%s",
                                    "firstSurname": "%s",
                                    "secondSurname": "%s",
                                    "birthDate": "%s",
                                    "gender": "%s"
                                }
                                """.formatted(name, firstSurname, secondSurname, birthDate, gender);

                final String jsonResponse = """
                                {
                                    "name": "%s",
                                    "firstSurname": "%s",
                                    "secondSurname": "%s",
                                    "birthDate": "%s",
                                    "gender": "%s"
                                }
                                """.formatted(name, firstSurname, secondSurname, birthDate, gender);

                // Act
                mockMvc.perform(post("/api/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonContent))
                                .andExpect(status().isOk())
                                .andExpect(content().json(jsonResponse));

                // Assert
                verify(userService).update(
                                argThat(dto -> dto.name().equals(name)
                                                && dto.firstSurname().equals(firstSurname)
                                                && dto.secondSurname().equals(secondSurname)
                                                && dto.birthDate().equals(birthDate)
                                                && dto.gender().equals(gender)),
                                anyString());
        }

}
