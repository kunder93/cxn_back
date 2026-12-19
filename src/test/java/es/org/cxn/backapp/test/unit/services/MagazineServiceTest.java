package es.org.cxn.backapp.test.unit.services;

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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.multipart.MultipartFile;

import es.org.cxn.backapp.model.form.requests.member_resources.AddMagazineRequestDto;
import es.org.cxn.backapp.model.form.requests.member_resources.AuthorRequest;
import es.org.cxn.backapp.model.persistence.PersistentAuthorEntity;
import es.org.cxn.backapp.model.persistence.PersistentMagazineEntity;
import es.org.cxn.backapp.repository.AuthorEntityRepository;
import es.org.cxn.backapp.repository.MagazineEntityRepository;
import es.org.cxn.backapp.service.ImageStorageService;
import es.org.cxn.backapp.service.dto.MagazineDataImageDto;
import es.org.cxn.backapp.service.exceptions.MagazineServiceException;
import es.org.cxn.backapp.service.impl.DefaultMagazineService;
import es.org.cxn.backapp.service.impl.storage.FileLocation;

/**
 * Unit tests for {@link DefaultMagazineService}.
 *
 * <p>
 * Verifies magazine creation with existing or new authors, cover image storage failure handling, magazine and cover
 * image lookup, listing, and deletion.
 * </p>
 */
class MagazineServiceTest {

    /**
     * Mock repository for persisting and querying {@link PersistentMagazineEntity} records.
     */
    @Mock
    private MagazineEntityRepository magazineRepository;

    /**
     * Mock repository for persisting and querying {@link PersistentAuthorEntity} records.
     */
    @Mock
    private AuthorEntityRepository authorRepository;

    /**
     * Mock service used to store and load magazine cover images.
     */
    @Mock
    private ImageStorageService imageStorageService;

    /**
     * Mock multipart file representing an uploaded magazine cover image.
     */
    @Mock
    private MultipartFile mockFile;

    /**
     * Service instance under test with mocked dependencies injected.
     */
    @InjectMocks
    private DefaultMagazineService service;

    /**
     * Default constructor for the integration test class.
     */
    MagazineServiceTest() {
        // Default constructor
    }

    /**
     * Initializes Mockito mocks and constructs {@link #service} before each test.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new DefaultMagazineService(magazineRepository, authorRepository, imageStorageService);
    }

    /**
     * Verifies that {@link DefaultMagazineService#add} throws {@link MagazineServiceException} when saving the cover
     * image fails with an {@link IOException}.
     *
     * @throws Exception if configuring mocks or executing the test fails
     */
    @Test
    void testAddMagazineWhenImageFailsShouldThrowException() throws Exception {
        final int editionNumber = 1;
        final int pagesAmount = 10;
        final int firstArgumentIndex = 0;

        var request = new AddMagazineRequestDto("1234-5678", "Test", "Publisher", editionNumber, "desc", pagesAmount,
                LocalDate.now(), "EN", List.of(new AuthorRequest("John", "Doe")));

        when(authorRepository.findByFirstNameAndLastName("John", "Doe")).thenReturn(null);
        when(authorRepository.save(any())).thenAnswer(inv -> inv.getArgument(firstArgumentIndex));
        when(imageStorageService.saveImage(any(), eq(FileLocation.MAGAZINE_COVERS)))
                .thenThrow(new IOException("IO error"));

        assertThrows(MagazineServiceException.class, () -> service.add(request, mockFile));
    }

    /**
     * Verifies that {@link DefaultMagazineService#add} reuses an existing author without saving a duplicate
     * {@link PersistentAuthorEntity}.
     *
     * @throws Exception if configuring mocks or executing the test fails
     */
    @Test
    void testAddMagazineWithExistingAuthorShouldReuseAuthor() throws Exception {
        final int editionNumber = 1;
        final int pagesAmount = 100;
        final int publishYear = 2024;
        final int publishMonth = 1;
        final int publishDay = 1;

        // Arrange
        var existingAuthor = new PersistentAuthorEntity();
        existingAuthor.setFirstName("Jane");
        existingAuthor.setLastName("Doe");

        var authorRequest = new AuthorRequest("Jane", "Doe");

        var request = new AddMagazineRequestDto("1234-5678", "Test Title", "Test Publisher", editionNumber,
                "Test description", pagesAmount, LocalDate.of(publishYear, publishMonth, publishDay), "EN",
                List.of(authorRequest));

        // Mock repository behavior
        when(authorRepository.findByFirstNameAndLastName("Jane", "Doe")).thenReturn(existingAuthor);
        when(imageStorageService.saveImage(any(), eq(FileLocation.MAGAZINE_COVERS))).thenReturn("covers/image.jpg");

        var savedMagazine = new PersistentMagazineEntity();
        savedMagazine.setIssn("1234-5678");
        when(magazineRepository.save(any())).thenReturn(savedMagazine);

        // Act
        var result = service.add(request, mockFile);

        // Assert
        assertNotNull(result);
        assertEquals("1234-5678", result.getIssn());
        verify(authorRepository, never()).save(any()); // Should not create a new author
    }

    /**
     * Verifies that {@link DefaultMagazineService#add} creates a new author when none exists, stores the cover image,
     * and saves the magazine with its author.
     *
     * @throws Exception if configuring mocks or executing the test fails
     */
    @Test
    void testAddMagazineWithNewAuthorShouldSaveMagazine() throws Exception {
        final int editionNumber = 1;
        final int pagesAmount = 100;
        final int firstArgumentIndex = 0;
        final int expectedAuthorsCount = 1;

        var authorRequest = new AuthorRequest("John", "Doe");
        var request = new AddMagazineRequestDto("1234-5678", "Test Magazine", "Test Publisher", editionNumber,
                "Some description", pagesAmount, LocalDate.now(), "English", List.of(authorRequest));

        when(authorRepository.findByFirstNameAndLastName("John", "Doe")).thenReturn(null);
        when(authorRepository.save(any())).thenAnswer(inv -> inv.getArgument(firstArgumentIndex));
        when(imageStorageService.saveImage(any(), eq(FileLocation.MAGAZINE_COVERS))).thenReturn("path/to/image");
        when(magazineRepository.save(any())).thenAnswer(inv -> inv.getArgument(firstArgumentIndex));

        var result = service.add(request, mockFile);

        assertEquals("1234-5678", result.getIssn());
        assertEquals("path/to/image", result.getCoverSrc());
        assertEquals(expectedAuthorsCount, result.getAuthors().size());
    }

    /**
     * Verifies that {@link DefaultMagazineService#findImage(String)} loads and returns the cover image bytes for a
     * magazine with a stored cover path.
     *
     * @throws Exception if configuring mocks or executing the test fails
     */
    @Test
    void testFindImageShouldLoadImage() throws Exception {
        final byte[] expectedImageBytes = new byte[] { 1, 2, 3 };
        var magazine = new PersistentMagazineEntity();
        magazine.setIssn("1234-5678");
        magazine.setCoverSrc("cover/path");

        when(magazineRepository.findById("1234-5678")).thenReturn(Optional.of(magazine));
        when(imageStorageService.loadImage("cover/path")).thenReturn(expectedImageBytes);

        var result = service.findImage("1234-5678");
        assertArrayEquals(expectedImageBytes, result);
    }

    /**
     * Verifies that {@link DefaultMagazineService#find(String)} returns the matching {@link PersistentMagazineEntity}
     * when found by ISSN.
     *
     * @throws Exception if configuring mocks or executing the test fails
     */
    @Test
    void testFindMagazineExistingShouldReturn() throws Exception {
        var magazine = new PersistentMagazineEntity();
        magazine.setIssn("1234-5678");

        when(magazineRepository.findById("1234-5678")).thenReturn(Optional.of(magazine));

        var result = service.find("1234-5678");
        assertEquals("1234-5678", result.getIssn());
    }

    /**
     * Verifies that {@link DefaultMagazineService#find(String)} throws {@link MagazineServiceException} when no
     * magazine matches the requested ISSN.
     */
    @Test
    void testFindMagazineNotFoundShouldThrowException() {
        when(magazineRepository.findById("notfound")).thenReturn(Optional.empty());
        assertThrows(MagazineServiceException.class, () -> service.find("notfound"));
    }

    /**
     * Verifies that {@link DefaultMagazineService#getAll()} maps persisted magazines into {@link MagazineDataImageDto}
     * entries.
     */
    @Test
    void testGetAllMagazinesShouldReturnList() {
        final int expectedEditionNumber = 1;
        final int expectedPagesAmount = 50;
        final int expectedListSize = 1;
        final int firstElementIndex = 0;

        var magazine = new PersistentMagazineEntity();
        magazine.setIssn("issn1");
        magazine.setTitle("Magazine 1");
        magazine.setPublisher("Publisher");
        magazine.setEditionNumber(expectedEditionNumber);
        magazine.setDescription("desc");
        magazine.setPublishDate(LocalDate.now());
        magazine.setPagesAmount(expectedPagesAmount);
        magazine.setLanguage("ES");

        var author = new PersistentAuthorEntity();
        author.setFirstName("Ana");
        author.setLastName("Gomez");
        magazine.setAuthors(Set.of(author));

        when(magazineRepository.findAll()).thenReturn(List.of(magazine));

        List<MagazineDataImageDto> result = service.getAll();
        assertEquals(expectedListSize, result.size());
        assertEquals("issn1", result.get(firstElementIndex).issn());
    }

    /**
     * Verifies that {@link DefaultMagazineService#remove(String)} deletes the magazine when its ISSN exists in the
     * repository.
     *
     * @throws Exception if configuring mocks or executing the test fails
     */
    @Test
    void testRemoveExistingShouldDelete() throws Exception {
        when(magazineRepository.existsById("issn1")).thenReturn(true);
        service.remove("issn1");
        verify(magazineRepository).deleteById("issn1");
    }

    /**
     * Verifies that {@link DefaultMagazineService#remove(String)} throws {@link MagazineServiceException} when the
     * target ISSN does not exist.
     */
    @Test
    void testRemoveNotExistingShouldThrowException() {
        when(magazineRepository.existsById("issn1")).thenReturn(false);
        assertThrows(MagazineServiceException.class, () -> service.remove("issn1"));
    }
}
