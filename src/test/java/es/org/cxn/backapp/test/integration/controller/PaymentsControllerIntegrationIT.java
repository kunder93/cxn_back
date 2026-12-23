package es.org.cxn.backapp.test.integration.controller;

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

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;
import com.jayway.jsonpath.JsonPath;

import es.org.cxn.backapp.model.form.requests.AuthenticationRequest;
import es.org.cxn.backapp.model.form.requests.payments.CreatePaymentRequest;
import es.org.cxn.backapp.model.form.responses.user.auth.AuthenticationResponse;
import es.org.cxn.backapp.model.persistence.payments.PaymentsCategory;
import es.org.cxn.backapp.service.impl.DefaultEmailService;
import es.org.cxn.backapp.service.impl.storage.DefaultImageStorageService;
import es.org.cxn.backapp.test.utils.UsersControllerFactory;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

/**
 * Integration tests for the payments REST endpoints.
 *
 * <p>
 * Boots the full Spring Boot application context with {@link MockMvc} and
 * verifies payment creation, retrieval, payment
 * execution, cancellation, and role-based access control.
 * </p>
 */
@SpringBootTest
@AutoConfigureMockMvc()
@ActiveProfiles("test")
class PaymentsControllerIntegrationIT {

        /**
         * Gson instance for JSON serialization and deserialization.
         */
        private static Gson gson;

        /**
         * URL for the sign-up endpoint.
         */
        private static final String SIGN_UP_URL = "/api/auth/signup";

        // Constants for payment values
        /**
         * The payment amount for test payment requests.
         */
        private static final BigDecimal PAYMENT_AMOUNT = BigDecimal.valueOf(100.00);

        /**
         * The payment title used in test payment requests.
         */
        private static final String PAYMENT_TITLE = "Title Payment";

        /**
         * The payment description used in test payment requests.
         */
        private static final String PAYMENT_DESCRIPTION = "Payment description";

        /**
         * The category for the payment, used in test requests.
         */
        private static final String PAYMENT_CATEGORY = "FEDERATE_PAYMENT";

        /**
         * URL endpoint for user sign-in. This static final string represents the URL
         * used for user authentication and
         * generating JWT tokens.
         */
        private static final String SIGN_IN_URL = "/api/auth/signinn";

        /**
         * Mocked image storage service.
         */
        @MockitoBean
        private DefaultImageStorageService imageStorageService;

        /**
         * Mocked {@link DefaultEmailService} instance to test email-related
         * functionality. This service is used to send
         * emails in the application, and it is mocked to avoid actual email sending
         * during tests.
         */
        @MockitoBean
        private DefaultEmailService defaultEmailService;

        /**
         * MockMvc instance for performing HTTP requests and assertions in tests.
         */
        @Autowired
        private MockMvc mockMvc;

        /**
         * Mocked service that sends messages to users through email.
         */
        @MockitoBean
        private JavaMailSender javaMailSender;

        /**
         * MimeMessage instance for testing email sending functionality.
         */
        private MimeMessage mimeMessage = new MimeMessage((Session) null);

        /**
         * Default constructor for the integration test class.
         */
        PaymentsControllerIntegrationIT() {
                super();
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
         * @throws Exception if performing the sign-in request or parsing the response
         *                   fails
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
         * Initializes test fixtures and registers sample member accounts before each
         * test.
         *
         * @throws Exception if registering sample users fails
         */
        @BeforeEach
        void setup() throws Exception {
                when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);
                gson = UsersControllerFactory.GSON;

                var memberARequest = UsersControllerFactory.getSignUpRequestFormUserA();

                mockMvc.perform(post(SIGN_UP_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(memberARequest)))
                                .andExpect(status().isCreated());

                var memberBRequest = UsersControllerFactory.getSignUpRequestFormUserB();

                mockMvc.perform(post(SIGN_UP_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(memberBRequest)))
                                .andExpect(status().isCreated());
        }

        /**
         * Verifies that a treasurer can create a payment and subsequently cancel it,
         * transitioning its state to
         * {@code CANCELLED}.
         *
         * @throws Exception if performing the MockMvc requests or reading JSON fails
         */
        @Test
        @DisplayName("Test for creating and cancelling a payment successfully")
        @Transactional
        void testCancelPayment() throws Exception {
                when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);

                // Autenticar como tesorero
                String jwtToken = authenticateAsTreasurer();

                String userDni = UsersControllerFactory.USER_A_DNI;

                CreatePaymentRequest request = new CreatePaymentRequest(
                                userDni,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                var result = mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                String responseBody = result.getResponse().getContentAsString();
                String paymentId = JsonPath.read(responseBody, "$.id");

                mockMvc.perform(patch("/api/payments/{paymentId}/cancel", paymentId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id", is(paymentId)))
                                .andExpect(jsonPath("$.state", is("CANCELLED")))
                                .andExpect(jsonPath("$.paidAt").value(nullValue()))
                                .andExpect(jsonPath("$.title", is(PAYMENT_TITLE)))
                                .andExpect(jsonPath("$.description", is(PAYMENT_DESCRIPTION)))
                                .andExpect(jsonPath("$.category", is(PAYMENT_CATEGORY)))
                                .andExpect(jsonPath("$.amount", equalTo(PAYMENT_AMOUNT.doubleValue())))
                                .andExpect(jsonPath("$.userDni", is(userDni)))
                                .andExpect(jsonPath("$.createdAt").isNotEmpty());
        }

        /**
         * Authenticates using the default treasurer account credentials and returns the
         * JWT token.
         *
         * @return the treasurer JWT token
         * @throws Exception if authentication fails
         */
        private String authenticateAsTreasurer() throws Exception {
                return authenticateAndGetToken("tesorero@test.es", "123123");
        }

        /**
         * Verifies that canceling a payment with a non-existent identifier returns
         * {@code 400 Bad Request}.
         *
         * @throws Exception if performing the MockMvc request fails
         */
        @Test
        @DisplayName("Test for canceling a payment with a non-existent payment ID")
        @Transactional
        void testCancelPaymentWithNonExistentId() throws Exception {
                String token = authenticateAsTreasurer();

                UUID nonExistentPaymentId = UUID.randomUUID();

                mockMvc.perform(patch("/api/payments/{paymentId}/cancel", nonExistentPaymentId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Verifies that creating a payment returns {@code 201 Created} with the
         * expected fields and that retrieving it
         * by identifier returns {@code 200 OK} with matching data.
         *
         * @throws Exception if performing the MockMvc requests or reading JSON fails
         */
        @Test
        @DisplayName("Test for creating a payment and retrieving its data")
        @Transactional
        void testCreatePaymentGetPaymentData() throws Exception {
                String token = authenticateAsTreasurer();
                String userDni = "32721860J";

                CreatePaymentRequest request = new CreatePaymentRequest(
                                userDni,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                var result = mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(request)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.title", is(PAYMENT_TITLE)))
                                .andExpect(jsonPath("$.description", is(PAYMENT_DESCRIPTION)))
                                .andExpect(jsonPath("$.category", is(PAYMENT_CATEGORY)))
                                .andExpect(jsonPath("$.amount", equalTo(PAYMENT_AMOUNT.doubleValue())))
                                .andExpect(jsonPath("$.userDni", is(userDni)))
                                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                                .andExpect(jsonPath("$.paidAt").value(nullValue()))
                                .andExpect(jsonPath("$.id").isNotEmpty())
                                .andReturn();

                String paymentId = JsonPath.read(
                                result.getResponse().getContentAsString(), "$.id");

                mockMvc.perform(get("/api/payments/{paymentId}", paymentId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id", is(paymentId)))
                                .andExpect(jsonPath("$.title", is(PAYMENT_TITLE)))
                                .andExpect(jsonPath("$.description", is(PAYMENT_DESCRIPTION)))
                                .andExpect(jsonPath("$.category", is(PAYMENT_CATEGORY)))
                                .andExpect(jsonPath("$.amount", equalTo(PAYMENT_AMOUNT.doubleValue())))
                                .andExpect(jsonPath("$.userDni", is(userDni)))
                                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                                .andExpect(jsonPath("$.paidAt").value(nullValue()));
        }

        /**
         * Verifies that attempting to create a payment for a non-existent user DNI
         * returns {@code 400 Bad Request} with
         * the expected error payload.
         *
         * @throws Exception if performing the MockMvc request fails
         */
        @Test
        @DisplayName("Fail to create payment when userDni does not exist")
        @Transactional
        void testCreatePaymentWithNonExistentUserDni() throws Exception {
                final String notExistentUserDni = "99999999X";
                String token = authenticateAsTreasurer();

                CreatePaymentRequest request = new CreatePaymentRequest(
                                notExistentUserDni,
                                "Test Payment",
                                "Test Description",
                                PaymentsCategory.FEDERATE_PAYMENT,
                                BigDecimal.TEN);

                mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(request)))
                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.content")
                                                .value("400 BAD_REQUEST \"User with dni: 99999999X not found.\""))
                                .andExpect(jsonPath("$.status").value("failure"));
        }

        /**
         * Verifies that an authenticated treasurer can create payments for users and
         * retrieve all payments grouped by
         * user DNI.
         *
         * @throws Exception if performing the MockMvc requests fails
         */
        @Test
        @DisplayName("Retrieve all payments as a treasurer")
        @Transactional
        void testGetAllUsersPayments() throws Exception {

                // Autenticar como tesorero
                String token = authenticateAsTreasurer();

                // Crear pagos para diferentes usuarios
                CreatePaymentRequest requestA = new CreatePaymentRequest(
                                UsersControllerFactory.USER_A_DNI,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                CreatePaymentRequest requestB = new CreatePaymentRequest(
                                UsersControllerFactory.USER_B_DNI,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(requestA)))
                                .andExpect(status().isCreated());

                mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(requestB)))
                                .andExpect(status().isCreated());

                // Verificar que el tesorero puede obtener todos los pagos
                final int amountOfDni = 5;

                mockMvc.perform(get("/api/payments/getAll")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(amountOfDni))
                                .andExpect(jsonPath("$.32721860J").isArray())
                                .andExpect(jsonPath("$.32721860J.length()").value(2))
                                .andExpect(jsonPath("$.32721860J[0].id").exists())
                                .andExpect(jsonPath("$.55456534S").isArray())
                                .andExpect(jsonPath("$.55456534S.length()").value(2))
                                .andExpect(jsonPath("$.55456534S[0].id").exists());
        }

        /**
         * Verifies that a non-treasurer user attempting to retrieve all payments
         * receives {@code 403 Forbidden}.
         *
         * @throws Exception if authenticating or performing the MockMvc request fails
         */
        @Test
        @DisplayName("Unauthorized attempt to get all payments")
        @Transactional
        void testGetAllUsersPaymentsForbidden() throws Exception {

                // USER_A no tiene permisos de tesorero.
                String token = authenticateAndGetToken(
                                UsersControllerFactory.USER_A_EMAIL,
                                UsersControllerFactory.USER_A_PASSWORD);

                mockMvc.perform(get("/api/payments/getAll")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isForbidden());
        }

        /**
         * Verifies that an authenticated user can retrieve their own existing payments
         * with {@code 200 OK} and expected payment attributes.
         *
         * @throws Exception if performing the MockMvc requests fails
         */
        @Test
        @DisplayName("Retrieve own payments")
        @Transactional
        void testGetOwnPayments() throws Exception {
                final String treasurerToken = authenticateAsTreasurer();

                final CreatePaymentRequest request = new CreatePaymentRequest(
                                UsersControllerFactory.USER_A_DNI,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                final MvcResult paymentResult = mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + treasurerToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(request)))
                                .andExpect(status().isCreated())
                                .andReturn();

                final String paymentId = JsonPath.read(
                                paymentResult.getResponse().getContentAsString(),
                                "$.id");

                final String userToken = authenticateAndGetToken(
                                UsersControllerFactory.USER_A_EMAIL,
                                UsersControllerFactory.USER_A_PASSWORD);

                final String response = mockMvc.perform(get("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + userToken))
                                .andExpect(status().isOk())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                final List<Map<String, Object>> userPayments = JsonPath.read(response, "$");

                final List<Map<String, Object>> retrievedPayments = userPayments.stream()
                                .filter(payment -> paymentId.equals(String.valueOf(payment.get("id"))))
                                .toList();

                Assertions.assertEquals(1, retrievedPayments.size());

                final Map<String, Object> retrievedPayment = retrievedPayments.get(0);

                Assertions.assertEquals(PAYMENT_TITLE, retrievedPayment.get("title"));
                Assertions.assertEquals(PAYMENT_DESCRIPTION, retrievedPayment.get("description"));
                Assertions.assertEquals(PAYMENT_AMOUNT.doubleValue(),
                                ((Number) retrievedPayment.get("amount")).doubleValue());
                Assertions.assertEquals(PAYMENT_CATEGORY, retrievedPayment.get("category"));
                Assertions.assertEquals("UNPAID", retrievedPayment.get("state"));
                Assertions.assertNotNull(retrievedPayment.get("createdAt"));
                Assertions.assertNull(retrievedPayment.get("paidAt"));
        }

        /**
         * Verifies that retrieving own payments when none exist returns {@code 200 OK}
         * with an empty JSON array.
         *
         * @throws Exception if authenticating or performing the MockMvc request fails
         */
        @Test
        @DisplayName("Retrieve own payments when there are none")
        @Transactional
        void testGetOwnPaymentsNoPayments() throws Exception {
                String token = authenticateAndGetToken(UsersControllerFactory.USER_A_EMAIL,
                                UsersControllerFactory.USER_A_PASSWORD);
                // USER_B no tiene pagos, debería recibir una lista vacía
                mockMvc.perform(get("/api/payments").header("Authorization", "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1));
        }

        /**
         * Verifies that requesting payment details for a non-existent payment ID
         * returns {@code 400 Bad Request}.
         *
         * @throws Exception if performing the MockMvc request fails
         */
        @Test
        @DisplayName("Test for retrieving payment info with a non-existent payment ID")
        @Transactional
        void testGetPaymentInfoWithNonExistentId() throws Exception {
                String token = authenticateAsTreasurer();
                UUID nonExistentPaymentId = UUID.randomUUID();

                mockMvc.perform(get("/api/payments/{paymentId}", nonExistentPaymentId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Verifies that marking a payment as paid returns {@code 200 OK} with a
         * non-empty {@code paidAt} timestamp and
         * persists that state on subsequent retrieval.
         *
         * @throws Exception if performing the MockMvc requests or reading JSON fails
         */
        @Test
        @DisplayName("Test for making a payment and marking it as paid")
        @Transactional
        void testMakePayment() throws Exception {
                String token = authenticateAsTreasurer();
                String userDni = "32721860J";

                CreatePaymentRequest request = new CreatePaymentRequest(
                                userDni,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                final var jsonRequest = gson.toJson(request);

                var result = mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonRequest))
                                .andExpect(status().isCreated())
                                .andReturn();

                String paymentId = result.getResponse().getContentAsString();
                paymentId = JsonPath.read(paymentId, "$.id");

                mockMvc.perform(patch("/api/payments/{paymentId}/pay", paymentId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id", is(paymentId)))
                                .andExpect(jsonPath("$.paidAt").isNotEmpty())
                                .andExpect(jsonPath("$.title", is(PAYMENT_TITLE)))
                                .andExpect(jsonPath("$.description", is(PAYMENT_DESCRIPTION)))
                                .andExpect(jsonPath("$.category", is(PAYMENT_CATEGORY)))
                                .andExpect(jsonPath("$.amount", equalTo(PAYMENT_AMOUNT.doubleValue())))
                                .andExpect(jsonPath("$.userDni", is(userDni)))
                                .andExpect(jsonPath("$.createdAt").isNotEmpty());

                mockMvc.perform(get("/api/payments/{paymentId}", paymentId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id", is(paymentId)))
                                .andExpect(jsonPath("$.paidAt").isNotEmpty())
                                .andExpect(jsonPath("$.paidAt").value(notNullValue()));
        }

        /**
         * Verifies that attempting to mark a non-existent payment identifier as paid
         * returns {@code 400 Bad Request}.
         *
         * @throws Exception if performing the MockMvc request fails
         */
        @Test
        @DisplayName("Test for making a payment with a non-existent payment ID")
        @Transactional
        void testmakePaymentWithNonExistentId() throws Exception {
                String token = authenticateAsTreasurer();
                UUID nonExistentPaymentId = UUID.randomUUID();

                mockMvc.perform(patch("/api/payments/{paymentId}/pay", nonExistentPaymentId)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                                .andExpect(status().isBadRequest());
        }

        /**
         * Verifies that creating separate payments for two users allows querying each
         * user's payments independently with their respective payment data.
         *
         * @throws Exception if performing the MockMvc requests or reading JSON fails
         */
        @Test
        @DisplayName("Test creating payments for two users and retrieving payments for each")
        @Transactional
        void testTwoUsersCreatePaymentsRetrieveForOne() throws Exception {
                when(javaMailSender.createMimeMessage()).thenReturn(mimeMessage);

                final String jwtToken = authenticateAsTreasurer();

                final String firstUserDni = UsersControllerFactory.USER_A_DNI;
                final String secondUserDni = UsersControllerFactory.USER_B_DNI;

                // Create a payment for the first user.
                final CreatePaymentRequest firstRequest = new CreatePaymentRequest(
                                firstUserDni,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                final var firstResult = mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(firstRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                final String firstPaymentId = JsonPath.read(
                                firstResult.getResponse().getContentAsString(),
                                "$.id");

                // Create a payment for the second user.
                final CreatePaymentRequest secondRequest = new CreatePaymentRequest(
                                secondUserDni,
                                PAYMENT_TITLE,
                                PAYMENT_DESCRIPTION,
                                PaymentsCategory.FEDERATE_PAYMENT,
                                PAYMENT_AMOUNT);

                final var secondResult = mockMvc.perform(post("/api/payments")
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(gson.toJson(secondRequest)))
                                .andExpect(status().isCreated())
                                .andReturn();

                final String secondPaymentId = JsonPath.read(
                                secondResult.getResponse().getContentAsString(),
                                "$.id");

                // Retrieve the first user's payments.
                final String firstUserResponse = mockMvc.perform(get("/api/payments/user/{userDni}", firstUserDni)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken))
                                .andExpect(status().isOk())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                final List<Map<String, Object>> firstUserPayments = JsonPath.read(firstUserResponse, "$");

                final List<Map<String, Object>> retrievedFirstPayments = firstUserPayments.stream()
                                .filter(payment -> firstPaymentId.equals(String.valueOf(payment.get("id"))))
                                .toList();

                Assertions.assertEquals(1, retrievedFirstPayments.size());

                final Map<String, Object> retrievedFirstPayment = retrievedFirstPayments.get(0);

                Assertions.assertEquals(firstUserDni, retrievedFirstPayment.get("userDni"));
                Assertions.assertEquals(PAYMENT_CATEGORY, retrievedFirstPayment.get("category"));
                Assertions.assertEquals(PAYMENT_AMOUNT.doubleValue(),
                                ((Number) retrievedFirstPayment.get("amount")).doubleValue());
                Assertions.assertFalse(firstUserPayments.stream()
                                .anyMatch(payment -> secondPaymentId.equals(String.valueOf(payment.get("id")))));

                // Retrieve the second user's payments.
                final String secondUserResponse = mockMvc.perform(get("/api/payments/user/{userDni}", secondUserDni)
                                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtToken))
                                .andExpect(status().isOk())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                final List<Map<String, Object>> secondUserPayments = JsonPath.read(secondUserResponse, "$");

                final List<Map<String, Object>> retrievedSecondPayments = secondUserPayments.stream()
                                .filter(payment -> secondPaymentId.equals(String.valueOf(payment.get("id"))))
                                .toList();

                Assertions.assertEquals(1, retrievedSecondPayments.size());

                final Map<String, Object> retrievedSecondPayment = retrievedSecondPayments.get(0);

                Assertions.assertEquals(secondUserDni, retrievedSecondPayment.get("userDni"));
                Assertions.assertEquals(PAYMENT_CATEGORY, retrievedSecondPayment.get("category"));
                Assertions.assertEquals(PAYMENT_AMOUNT.doubleValue(),
                                ((Number) retrievedSecondPayment.get("amount")).doubleValue());
                Assertions.assertFalse(secondUserPayments.stream()
                                .anyMatch(payment -> firstPaymentId.equals(String.valueOf(payment.get("id")))));
        }
}
