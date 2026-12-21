package es.org.cxn.backapp.test.unit.validation;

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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.org.cxn.backapp.model.form.requests.AddActivityRequestData;

/**
 * Unit tests for Jakarta Bean Validation constraints on {@link AddActivityRequestData}.
 *
 * <p>
 * Verifies null-constraint violations on required fields ({@code category}, {@code description}, {@code endDate},
 * {@code startDate}, and {@code title}) as well as acceptance of a valid request payload.
 * </p>
 *
 * @see AddActivityRequestData
 */
class TestAddActivityRequest {

    /**
     * Validator instance used to perform validation on the {@link AddActivityRequestData} objects. This validator is
     * configured using Jakarta Bean Validation (JSR 303/380) and is used to ensure that the fields of the
     * {@link AddActivityRequestData} class meet the validation constraints defined on them.
     */
    private Validator validator;

    /**
     * Default constructor for the test class.
     */
    TestAddActivityRequest() {
        // Default constructor
    }

    /**
     * Initializes the Jakarta Bean Validation {@link Validator} before each test.
     */
    @BeforeEach
    public void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    /**
     * Verifies that a {@code null} category triggers a validation violation on the {@code category} property.
     */
    @Test
    void testCategoryNotNull() {
        AddActivityRequestData request = new AddActivityRequestData("Valid Title", "This is a valid description.",
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), null);

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Category must not be null.");
        assertEquals("category", violations.iterator().next().getPropertyPath().toString());
    }

    /**
     * Verifies that a {@code null} description triggers a validation violation on the {@code description} property.
     */
    @Test
    void testDescriptionNotNull() {

        AddActivityRequestData request = new AddActivityRequestData("Valid Title", null,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), "Category");

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Description must not be null.");
        assertEquals("description", violations.iterator().next().getPropertyPath().toString());
    }

    /**
     * Verifies that a {@code null} end date triggers a validation violation on the {@code endDate} property.
     */
    @Test
    void testEndDateNotNull() {
        AddActivityRequestData request = new AddActivityRequestData("Valid Title", "This is a valid description.",
                LocalDateTime.now().plusDays(1), null, "Category");

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "End date must not be null.");
        assertEquals("endDate", violations.iterator().next().getPropertyPath().toString());
    }

    /**
     * Verifies that a {@code null} start date triggers a validation violation on the {@code startDate} property.
     */
    @Test
    void testStartDateNotNull() {

        AddActivityRequestData request = new AddActivityRequestData("Valid Title", "This is a valid description.", null,
                LocalDateTime.now().plusDays(2), "Category");

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Start date must not be null.");
        assertEquals("startDate", violations.iterator().next().getPropertyPath().toString());
    }

    /**
     * Verifies that a {@code null} title triggers a validation violation on the {@code title} property.
     */
    @Test
    void testTitleNotNull() {

        AddActivityRequestData request = new AddActivityRequestData(null, "This is a valid description.",
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(2), "Category");

        var violations = validator.validate(request);
        assertFalse(violations.isEmpty(), "Title must not be null.");
        assertEquals("title", violations.iterator().next().getPropertyPath().toString());
    }

    /**
     * Verifies that an {@link AddActivityRequestData} instance with all valid fields produces no constraint violations.
     */
    @Test
    void testValidAddActivityRequest() {
        AddActivityRequestData request = new AddActivityRequestData("Valid Title",
                "This is a valid description of the activity.", LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2), "Category");

        var violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Request should be valid.");
    }
}
