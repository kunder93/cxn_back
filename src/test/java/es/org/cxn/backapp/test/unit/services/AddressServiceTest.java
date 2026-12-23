
package es.org.cxn.backapp.test.unit.services;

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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.org.cxn.backapp.model.persistence.PersistentCountryEntity;
import es.org.cxn.backapp.repository.CountryEntityRepository;
import es.org.cxn.backapp.service.exceptions.AddressServiceException;
import es.org.cxn.backapp.service.impl.DefaultAddressService;

/**
 * Unit tests for the {@link DefaultAddressService} class.
 *
 * This test class verifies the behavior of the {@link DefaultAddressService}
 * methods
 * such as retrieving all countries and getting a specific country by its
 * numeric code.
 *
 * @author Santiago Paz.
 */
@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

      /**
       * Country numeric code represents a country through a number.
       */
      private static final int COUNTRY_NUMERIC_CODE = 123;

      /**
       * Mock instance of {@link CountryEntityRepository} to simulate repository
       * behavior
       * for testing purposes.
       */
      @Mock
      private CountryEntityRepository mockRepository;

      /**
       * Instance of {@link DefaultAddressService} with mocks injected.
       * This service is under test in this class.
       */
      @InjectMocks
      private DefaultAddressService addressService;

      /**
       * Default constructor for the test class.
       */
      AddressServiceTest() {
            // Default constructor
      }

      /**
       * Sets up the test environment before each test method.
       * Initializes mock objects and the service instance.
       */
      @BeforeEach
      void setUp() {
            addressService = new DefaultAddressService(mockRepository);
      }

      /**
       * Tests the behavior of {@link DefaultAddressService#getCountries()}.
       * <p>
       * This test verifies that the service correctly retrieves the list of
       * countries
       * from the repository.
       * </p>
       */
      @Test
      void testGetCountries() {
            // Arrange
            var country1 = new PersistentCountryEntity();
            var country2 = new PersistentCountryEntity();
            when(mockRepository.findAll())
                        .thenReturn(Arrays.asList(country1, country2));

            // Act
            var countries = addressService.getCountries();

            // Assert
            assertNotNull(countries, "The list of countries should not be null");
            assertEquals(
                        2, countries.size(),
                        "The list of countries should contain two elements");
            verify(mockRepository, times(1)).findAll();
      }

      /**
       * Tests the behavior of {@link DefaultAddressService#getCountry(Integer)}
       * when the country is found in the repository.
       * <p>
       * This test verifies that the service correctly returns the country entity
       * when it exists in the repository.
       * </p>
       *
       * @throws AddressServiceException if retrieving the country fails unexpectedly
       */
      @Test
      void testGetCountryFound() throws AddressServiceException {
            // Arrange
            var expectedCountry = new PersistentCountryEntity();
            when(mockRepository.findById(COUNTRY_NUMERIC_CODE))
                        .thenReturn(Optional.of(expectedCountry));

            // Act
            var country = addressService.getCountry(COUNTRY_NUMERIC_CODE);

            // Assert
            assertNotNull(country, "The country should not be null");
            assertEquals(
                        expectedCountry, country,
                        "The returned country should match the expected country");
            verify(mockRepository, times(1)).findById(COUNTRY_NUMERIC_CODE);
      }

      /**
       * Tests the behavior of {@link DefaultAddressService#getCountry(Integer)}
       * when the country is not found in the repository.
       * <p>
       * This test verifies that the service throws an
       * {@link AddressServiceException}
       * when the country does not exist in the repository.
       * </p>
       */
      @Test
      void testGetCountryNotFound() {
            // Arrange
            when(mockRepository.findById(COUNTRY_NUMERIC_CODE))
                        .thenReturn(Optional.empty());

            // Act & Assert
            var exception = assertThrows(
                        AddressServiceException.class,
                        () -> addressService.getCountry(COUNTRY_NUMERIC_CODE),
                        "Expected AddressServiceException when country is not found");
            assertTrue(
                        exception.getMessage()
                                    .contains("Country with numeric code: 123 not found"),
                        "Exception message should contain the correct country numeric code");
            verify(mockRepository, times(1)).findById(COUNTRY_NUMERIC_CODE);
      }
}
