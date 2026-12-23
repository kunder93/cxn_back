package es.org.cxn.backapp.test.unit.request;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockitoAnnotations;

import es.org.cxn.backapp.model.form.Constants;
import es.org.cxn.backapp.model.form.requests.SignUpRequestForm;
import es.org.cxn.backapp.model.persistence.user.UserType;

/**
 * Unit tests for {@link SignUpRequestForm}.
 *
 * <p>
 * Verifies accessor methods, bean validation constraints for birth dates and Spanish DNI formats, and equality and hash
 * code behavior.
 * </p>
 *
 * @see SignUpRequestForm
 */
class SignUpRequestTest {

        /**
         * A valid DNI (National Identification Number) used for testing. Format: 8 digits followed by a letter.
         */
        private static final String VALID_DNI = "12345678A";

        /**
         * A valid name for testing purposes. Represents a common given name.
         */
        private static final String VALID_NAME = "John";

        /**
         * A valid first surname (family name) for testing. Represents a common surname.
         */
        private static final String VALID_FIRST_SURNAME = "Doe";

        /**
         * A valid second surname (family name) for testing. Represents an additional surname.
         */
        private static final String VALID_SECOND_SURNAME = "Smith";

        /**
         * A valid birth date for testing. Format: yyyy-MM-dd.
         */
        private static final LocalDate VALID_BIRTH_DATE = LocalDate.of(1990, 1, 1);

        /**
         * A valid gender value for testing. Represents a common gender specification.
         */
        private static final String VALID_GENDER = "Male";

        /**
         * A valid password for testing purposes. Represents a typical password string.
         */
        private static final String VALID_PASSWORD = "password123";

        /**
         * A valid email address for testing purposes. Represents a standard email format.
         */
        private static final String VALID_EMAIL = "john.doe@example.com";

        /**
         * A valid postal code for testing. Represents a standard postal code format.
         */
        private static final String VALID_POSTAL_CODE = "12345";

        /**
         * A valid apartment number for testing purposes. Represents a typical apartment unit identifier.
         */
        private static final String VALID_APARTMENT_NUMBER = "1A";

        /**
         * A valid building name for testing purposes. Represents a typical building identifier.
         */
        private static final String VALID_BUILDING = "Building 1";

        /**
         * A valid street name for testing purposes. Represents a common street name.
         */
        private static final String VALID_STREET = "Main Street";

        /**
         * A valid city name for testing purposes. Represents a common city name.
         */
        private static final String VALID_CITY = "City";

        /**
         * A valid kind of member type for testing. Represents a specific user type.
         */
        private static final UserType VALID_KIND_MEMBER = UserType.SOCIO_NUMERO;

        /**
         * A valid country numeric code for testing purposes. Represents a standard country numeric identifier.
         */
        private static final int VALID_COUNTRY_NUMERIC_CODE = 1;

        /**
         * A valid country subdivision name for testing purposes. Represents a standard administrative region or
         * subdivision.
         */
        private static final String VALID_COUNTRY_SUBDIVISION_NAME = "Subdivision";

        /**
         * Expected number of constraint violations for a single-field failure.
         */
        private static final int EXPECTED_SINGLE_VIOLATION = 1;

        /**
         * Character offset used to generate an over-length test input.
         */
        private static final int OVER_LENGTH_OFFSET = 1;

        /**
         * Sign up request with valid data.
         */
        private static final SignUpRequestForm SIGN_UP_REQUEST_FORM = new SignUpRequestForm(VALID_DNI, VALID_NAME,
                        VALID_FIRST_SURNAME, VALID_SECOND_SURNAME, VALID_BIRTH_DATE, VALID_GENDER, VALID_PASSWORD,
                        VALID_EMAIL,
                        VALID_POSTAL_CODE, VALID_APARTMENT_NUMBER, VALID_BUILDING, VALID_STREET, VALID_CITY,
                        VALID_KIND_MEMBER,
                        VALID_COUNTRY_NUMERIC_CODE, VALID_COUNTRY_SUBDIVISION_NAME, false, null);

        /**
         * Default constructor for the test class.
         */
        SignUpRequestTest() {
                // Default constructor
        }

        /**
         * Initializes Mockito annotations before each test execution.
         */
        @BeforeEach
        void setUp() {
                MockitoAnnotations.openMocks(this);

        }

        /**
         * Verifies {@link SignUpRequestForm} birth date validation across past, present, and future dates.
         */
        @Test
        void testBirthDateValidation() {
                var factory = Validation.buildDefaultValidatorFactory();
                var validator = factory.getValidator();
                // Create valid signUpRequestForm
                var signUpRequestForm = new SignUpRequestForm(VALID_DNI, VALID_NAME, VALID_FIRST_SURNAME,
                                VALID_SECOND_SURNAME,
                                VALID_BIRTH_DATE, VALID_GENDER, VALID_PASSWORD, VALID_EMAIL, VALID_POSTAL_CODE,
                                VALID_APARTMENT_NUMBER,
                                VALID_BUILDING, VALID_STREET, VALID_CITY, VALID_KIND_MEMBER, VALID_COUNTRY_NUMERIC_CODE,
                                VALID_COUNTRY_SUBDIVISION_NAME, false, null);

                // Caso 1: Los datos son válidos
                Set<ConstraintViolation<SignUpRequestForm>> violations = validator.validate(signUpRequestForm);
                assertTrue(violations.isEmpty(), "No se deben producir violaciones de restricciones");

                // Caso 2: Fecha futura
                final var futureDate = LocalDate.now().plusDays(1);
                signUpRequestForm = new SignUpRequestForm(VALID_DNI, VALID_NAME, VALID_FIRST_SURNAME,
                                VALID_SECOND_SURNAME,
                                futureDate, VALID_GENDER, VALID_PASSWORD, VALID_EMAIL, VALID_POSTAL_CODE,
                                VALID_APARTMENT_NUMBER,
                                VALID_BUILDING, VALID_STREET, VALID_CITY, VALID_KIND_MEMBER, VALID_COUNTRY_NUMERIC_CODE,
                                VALID_COUNTRY_SUBDIVISION_NAME, false, null);
                violations = validator.validate(signUpRequestForm);
                assertEquals(1, violations.size(), "only 1 violation");
                var violation = violations.iterator().next();
                assertEquals(Constants.BIRTH_DATE_PAST, violation.getMessage(), "Birth date must be in the past");

                // Caso 3: Fecha presente
                final var todayDate = LocalDate.now();
                signUpRequestForm = new SignUpRequestForm(VALID_DNI, VALID_NAME, VALID_FIRST_SURNAME,
                                VALID_SECOND_SURNAME,
                                todayDate, VALID_GENDER, VALID_PASSWORD, VALID_EMAIL, VALID_POSTAL_CODE,
                                VALID_APARTMENT_NUMBER,
                                VALID_BUILDING, VALID_STREET, VALID_CITY, VALID_KIND_MEMBER, VALID_COUNTRY_NUMERIC_CODE,
                                VALID_COUNTRY_SUBDIVISION_NAME, false, null);
                violations = validator.validate(signUpRequestForm);
                assertEquals(1, violations.size(), "only 1 violation");
                violation = violations.iterator().next();
                assertEquals(Constants.BIRTH_DATE_PAST, violation.getMessage(), "Birth date must be in the past");

                // Caso 4: Fecha pasada
                final var pastDate = LocalDate.now().minusYears(1);
                signUpRequestForm = new SignUpRequestForm(VALID_DNI, VALID_NAME, VALID_FIRST_SURNAME,
                                VALID_SECOND_SURNAME,
                                pastDate, VALID_GENDER, VALID_PASSWORD, VALID_EMAIL, VALID_POSTAL_CODE,
                                VALID_APARTMENT_NUMBER,
                                VALID_BUILDING, VALID_STREET, VALID_CITY, VALID_KIND_MEMBER, VALID_COUNTRY_NUMERIC_CODE,
                                VALID_COUNTRY_SUBDIVISION_NAME, false, null);

                violations = validator.validate(signUpRequestForm);
                assertTrue(violations.isEmpty(), "No se deben producir violaciones de restricciones");
        }

        /**
         * Verifies all component accessors on {@link SignUpRequestForm} return the expected values.
         */
        @Test
        void testBuilderAndGetters() {
                // Crear una instancia utilizando el constructor generado por Lombok
                var form = SIGN_UP_REQUEST_FORM;

                // Verificar que los valores se hayan establecido correctamente
                assertEquals(VALID_DNI, form.dni(), "dni getter.");
                assertEquals(VALID_NAME, form.name(), "name getter.");
                assertEquals(VALID_FIRST_SURNAME, form.firstSurname(), "first surname getter.");
                assertEquals(VALID_SECOND_SURNAME, form.secondSurname(), "second surname getter.");
                assertEquals(VALID_BIRTH_DATE, form.birthDate(), "birth date getter.");
                assertEquals(VALID_GENDER, form.gender(), "gender getter.");
                assertEquals(VALID_PASSWORD, form.password(), "password getter.");
                assertEquals(VALID_EMAIL, form.email(), "email getter.");
                assertEquals(VALID_POSTAL_CODE, form.postalCode(), "postal code getter");
                assertEquals(VALID_APARTMENT_NUMBER, form.apartmentNumber(), "Apartment number getter");
                assertEquals(VALID_BUILDING, form.building(), "building getter");
                assertEquals(VALID_STREET, form.street(), "street getter");
                assertEquals(VALID_CITY, form.city(), "city getter");
                assertEquals(VALID_KIND_MEMBER, form.kindMember(), "kind of member getter");
                assertEquals(VALID_COUNTRY_NUMERIC_CODE, form.countryNumericCode(), "country numeric code getter");
                assertEquals(VALID_COUNTRY_SUBDIVISION_NAME, form.countrySubdivisionName(),
                                "country subdivision name getter");
        }

        /**
         * Creates a {@link SignUpRequestForm} instance using valid default fields and the specified DNI.
         *
         * @param dni the DNI value to assign to the form
         * @return a {@link SignUpRequestForm} configured with the given DNI
         */
        private SignUpRequestForm createFormWithDni(final String dni) {
                return new SignUpRequestForm(dni, VALID_NAME, VALID_FIRST_SURNAME,
                                VALID_SECOND_SURNAME, VALID_BIRTH_DATE, VALID_GENDER, VALID_PASSWORD,
                                VALID_EMAIL, VALID_POSTAL_CODE, VALID_APARTMENT_NUMBER, VALID_BUILDING,
                                VALID_STREET, VALID_CITY, VALID_KIND_MEMBER, VALID_COUNTRY_NUMERIC_CODE,
                                VALID_COUNTRY_SUBDIVISION_NAME, false, null);
        }

        /**
         * Verifies {@link SignUpRequestForm} DNI validation for {@code null}, invalid lengths, missing letter, boundary
         * values, and special characters.
         */
        @Test
        void testDniValidation() {
                final var factory = Validation.buildDefaultValidatorFactory();
                final var validator = factory.getValidator();

                assertTrue(validator.validate(SIGN_UP_REQUEST_FORM).isEmpty(),
                                "No constraint violations should occur");

                for (final String validDni : List.of("00000000Z", "99999999Z")) {
                        assertTrue(validator.validate(createFormWithDni(validDni)).isEmpty(),
                                        "No constraint violations should occur");
                }

                final String[] invalidDnis = { null, "1234567Z", "123456789Z0", "123456789", "12345678Ñ" };
                for (final String invalidDni : invalidDnis) {
                        final var violations = validator.validate(createFormWithDni(invalidDni));
                        final var violation = violations.iterator().next();
                        assertEquals(Constants.DNI_BAD_FORMAT, violation.getMessage(),
                                        "DNI validation failed for: " + invalidDni);
                }
        }

        /**
         * Verifies {@link SignUpRequestForm#equals(Object)} and {@link SignUpRequestForm#hashCode()} for equal form
         * instances.
         */
        @Test
        void testEqualsAndHashCode() {
                // Crear dos instancias con los mismos valores
                var form1 = SIGN_UP_REQUEST_FORM;

                var form2 = SIGN_UP_REQUEST_FORM;

                //
                assertEquals(form1, form2, "Verificar que las instancias sean iguales según el método equals");
                assertEquals(form2, form1, "Verificar que las instancias sean iguales según el método equals");

                assertEquals(form1.hashCode(), form2.hashCode(),
                                "Verificar que los hashCode de las instancias sean iguales");

        }

        /**
         * Builds a {@link SignUpRequestForm} using valid default fields and the specified first surname.
         *
         * @param firstSurname the first surname value to assign to the form
         * @return a {@link SignUpRequestForm} configured with the given first surname
         */
        private SignUpRequestForm buildSignUpRequestForm(final String firstSurname) {
                return new SignUpRequestForm(
                                VALID_DNI, VALID_NAME, firstSurname, VALID_SECOND_SURNAME,
                                VALID_BIRTH_DATE, VALID_GENDER, VALID_PASSWORD, VALID_EMAIL,
                                VALID_POSTAL_CODE, VALID_APARTMENT_NUMBER, VALID_BUILDING,
                                VALID_STREET, VALID_CITY, VALID_KIND_MEMBER,
                                VALID_COUNTRY_NUMERIC_CODE, VALID_COUNTRY_SUBDIVISION_NAME,
                                false, null);
        }

        /**
         * Verifies that {@link SignUpRequestForm} accepts valid, whitespace-padded, and max-length first surnames.
         *
         * @param firstSurname the valid or boundary first surname candidate under test
         */
        @ParameterizedTest
        @MethodSource("validFirstSurnames")
        void testValidFirstSurname(final String firstSurname) {
                final var validator = Validation.buildDefaultValidatorFactory().getValidator();
                final var form = buildSignUpRequestForm(firstSurname);

                final Set<ConstraintViolation<SignUpRequestForm>> violations = validator.validate(form);

                assertTrue(violations.isEmpty(), "No se deben producir violaciones de restricciones");
        }

        /**
         * Provides valid, whitespace-padded, and maximum-length first surnames for parameterized validation tests.
         *
         * @return a stream of valid first surname test values
         */
        private static Stream<String> validFirstSurnames() {
                final var maxLengthSurname = "a".repeat(Constants.FIRST_SURNAME_MAX_LENGTH);
                return Stream.of(VALID_FIRST_SURNAME, "  Doe  ", maxLengthSurname);
        }

        /**
         * Verifies that {@link SignUpRequestForm} rejects null, empty, or blank first surnames.
         *
         * @param firstSurname the first surname candidate under test
         */
        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = { " ", "       " })
        void testBlankFirstSurname(final String firstSurname) {
                final var validator = Validation.buildDefaultValidatorFactory().getValidator();
                final var form = buildSignUpRequestForm(firstSurname);

                final Set<ConstraintViolation<SignUpRequestForm>> violations = validator.validate(form);

                assertEquals(EXPECTED_SINGLE_VIOLATION, violations.size(), "violates only 1");
                final var violation = violations.iterator().next();
                assertEquals(Constants.FIRST_SURNAME_NOT_BLANK, violation.getMessage(),
                                "First surname should not be null.");
        }

        /**
         * Verifies that {@link SignUpRequestForm} rejects first surnames exceeding {@code FIRST_SURNAME_MAX_LENGTH}.
         */
        @Test
        void testFirstSurnameExceedsMaxLength() {

                final var validator = Validation.buildDefaultValidatorFactory().getValidator();
                final var tooLongSurname = "a".repeat(Constants.FIRST_SURNAME_MAX_LENGTH + OVER_LENGTH_OFFSET);
                final var form = buildSignUpRequestForm(tooLongSurname);

                final Set<ConstraintViolation<SignUpRequestForm>> violations = validator.validate(form);

                assertEquals(EXPECTED_SINGLE_VIOLATION, violations.size(), "violates only 1");
                final var violation = violations.iterator().next();
                assertEquals(Constants.FIRST_SURNAME_MAX_LENGTH_MESSAGE, violation.getMessage(),
                                "First surname length must be less than or equal to FIRST_SURNAME_MAX_LENGTH");
        }

        /**
         * Builds a {@link SignUpRequestForm} instance populated with valid defaults and the given name.
         *
         * @param name the given name to assign to the request form
         * @return a configured {@link SignUpRequestForm} instance for validation tests
         */
        private SignUpRequestForm buildSignUpRequestFormWithName(final String name) {
                return new SignUpRequestForm(
                                VALID_DNI, name, VALID_FIRST_SURNAME, VALID_SECOND_SURNAME,
                                VALID_BIRTH_DATE, VALID_GENDER, VALID_PASSWORD, VALID_EMAIL,
                                VALID_POSTAL_CODE, VALID_APARTMENT_NUMBER, VALID_BUILDING,
                                VALID_STREET, VALID_CITY, VALID_KIND_MEMBER,
                                VALID_COUNTRY_NUMERIC_CODE, VALID_COUNTRY_SUBDIVISION_NAME,
                                false, null);
        }

        /**
         * Verifies that {@link SignUpRequestForm} accepts valid, whitespace-padded, and max-length names.
         *
         * @param name the given name candidate under test
         */
        @ParameterizedTest
        @MethodSource("validNames")
        void testValidName(final String name) {
                final var validator = Validation.buildDefaultValidatorFactory().getValidator();
                final var form = buildSignUpRequestFormWithName(name);

                final Set<ConstraintViolation<SignUpRequestForm>> violations = validator.validate(form);

                assertTrue(violations.isEmpty(), "No se deben producir violaciones de restricciones");
        }

        /**
         * Provides valid, whitespace-padded, and maximum-length given names for parameterized validation tests.
         *
         * @return a stream of valid given name test values
         */
        private static Stream<String> validNames() {
                final var maxLengthName = "a".repeat(Constants.NAME_MAX_LENGTH);
                return Stream.of(VALID_NAME, "  John  ", maxLengthName);
        }

        /**
         * Verifies that {@link SignUpRequestForm} rejects null, empty, or blank given names.
         *
         * @param name the blank or null given name candidate under test
         */
        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = { " ", "       " })
        void testBlankName(final String name) {
                final var validator = Validation.buildDefaultValidatorFactory().getValidator();
                final var form = buildSignUpRequestFormWithName(name);

                final Set<ConstraintViolation<SignUpRequestForm>> violations = validator.validate(form);

                assertEquals(EXPECTED_SINGLE_VIOLATION, violations.size(), "only 1");
                final var violation = violations.iterator().next();
                assertEquals(Constants.NAME_NOT_BLANK, violation.getMessage(), "Name must not be blank");
        }

        /**
         * Verifies that {@link SignUpRequestForm} rejects given names exceeding {@code NAME_MAX_LENGTH}.
         */
        @Test
        void testNameExceedsMaxLength() {
                final var validator = Validation.buildDefaultValidatorFactory().getValidator();
                final var tooLongName = "a".repeat(Constants.NAME_MAX_LENGTH + OVER_LENGTH_OFFSET);
                final var form = buildSignUpRequestFormWithName(tooLongName);

                final Set<ConstraintViolation<SignUpRequestForm>> violations = validator.validate(form);

                assertEquals(EXPECTED_SINGLE_VIOLATION, violations.size(), "only 1");
                final var violation = violations.iterator().next();
                assertEquals(Constants.NAME_MAX_LENGTH_MESSAGE, violation.getMessage(),
                                "Name length must be less than or equal to NAME_MAX_LENGTH");
        }

        /**
         * Builds a {@link SignUpRequestForm} using valid default fields and the specified second surname.
         *
         * @param secondSurname the second surname value to assign to the form
         * @return a {@link SignUpRequestForm} configured with the given second surname
         */
        private SignUpRequestForm buildFormWithSecondSurname(final String secondSurname) {
                return new SignUpRequestForm(
                                VALID_DNI, VALID_NAME, VALID_FIRST_SURNAME, secondSurname,
                                VALID_BIRTH_DATE, VALID_GENDER, VALID_PASSWORD, VALID_EMAIL,
                                VALID_POSTAL_CODE, VALID_APARTMENT_NUMBER, VALID_BUILDING,
                                VALID_STREET, VALID_CITY, VALID_KIND_MEMBER,
                                VALID_COUNTRY_NUMERIC_CODE, VALID_COUNTRY_SUBDIVISION_NAME,
                                false, null);
        }

        /**
         * Validates a form with the given second surname and asserts a single expected constraint violation.
         *
         * @param validator       the Bean Validation validator instance
         * @param secondSurname   the second surname value under test
         * @param expectedMessage the expected constraint violation message
         */
        private void assertSingleViolation(final Validator validator, final String secondSurname,
                        final String expectedMessage) {
                final var violations = validator.validate(buildFormWithSecondSurname(secondSurname));
                assertEquals(1, violations.size(), "violates only 1");
                final var violation = violations.iterator().next();
                assertEquals(expectedMessage, violation.getMessage());
        }

        /**
         * Verifies {@link SignUpRequestForm} second surname validation for blank, {@code null}, whitespace-padded,
         * boundary-length, and over-length values.
         */
        @Test
        void testSecondSurnameValidation() {
                final var validator = Validation.buildDefaultValidatorFactory().getValidator();

                assertTrue(validator.validate(buildFormWithSecondSurname(VALID_SECOND_SURNAME)).isEmpty(),
                                "No se deben producir violaciones de restricciones");
                assertTrue(validator.validate(buildFormWithSecondSurname("  Doe  ")).isEmpty(),
                                "No se deben producir violaciones de restricciones");
                assertTrue(validator.validate(
                                buildFormWithSecondSurname("a".repeat(Constants.SECOND_SURNAME_MAX_LENGTH))).isEmpty(),
                                "No se deben producir violaciones de restricciones");

                assertSingleViolation(validator, null, Constants.SECOND_SURNAME_NOT_BLANK);
                assertSingleViolation(validator, "", Constants.SECOND_SURNAME_NOT_BLANK);
                assertSingleViolation(validator, " ", Constants.SECOND_SURNAME_NOT_BLANK);
                assertSingleViolation(validator, "       ", Constants.SECOND_SURNAME_NOT_BLANK);
                assertSingleViolation(validator,
                                "a".repeat(Constants.SECOND_SURNAME_MAX_LENGTH + 1),
                                Constants.SECOND_SURNAME_MAX_LENGTH_MESSAGE);
        }
}
