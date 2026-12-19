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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.web.multipart.MultipartFile;

import es.org.cxn.backapp.model.persistence.PersistentActivityEntity;
import es.org.cxn.backapp.repository.ActivityEntityRepository;
import es.org.cxn.backapp.service.dto.ActivityDto;
import es.org.cxn.backapp.service.exceptions.activity.ActivityImageNotFoundException;
import es.org.cxn.backapp.service.exceptions.activity.ActivityNotFoundException;
import es.org.cxn.backapp.service.exceptions.activity.ActivityServiceException;
import es.org.cxn.backapp.service.impl.DefaultActivitiesService;
import es.org.cxn.backapp.service.impl.storage.DefaultImageStorageService;

/**
 * Unit tests for {@link DefaultActivitiesService} covering activity creation,
 * retrieval, listing, image loading, and deletion.
 *
 * <p>
 * Uses JUnit 5 and Mockito to mock {@link ActivityEntityRepository} and
 * {@link DefaultImageStorageService} and verify expected results and
 * exceptions.
 * </p>
 */
@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
class ActivitiesServiceTest {

    /**
     * Mocked repository for activity entities, used for interaction with the
     * database. This mock will simulate the behavior of the real repository in the
     * tests.
     */
    @Mock
    private ActivityEntityRepository activityRepository;

    /**
     * Mocked service for handling image storage operations, used to simulate
     * image-related functionality in activity creation.
     */
    @Mock
    private DefaultImageStorageService imageStorageService;

    /**
     * The service class under test. This instance will be injected with mocked
     * dependencies.
     */
    @InjectMocks
    private DefaultActivitiesService activitiesService;

    /**
     * A sample activity entity used across tests to verify the service's methods.
     * It represents an activity with a title, description, start and end times, and
     * a category. This entity is used to ensure the correct behavior of methods
     * such as {@link DefaultActivitiesService#addActivity}.
     */
    private PersistentActivityEntity sampleActivity;

    /**
     * The activity title.
     */
    private final String activityTitle = "Sample activity";

    /**
     * The activity description.
     */
    private final String activityDescription = "A sample description";

    /**
     * The activity start date.
     */
    private final LocalDateTime activityStartDate = LocalDateTime.now();

    /**
     * The activity end date.
     */
    private final LocalDateTime activityEndDate = LocalDateTime.now().plusHours(2);

    /**
     * The activity category.
     */
    private final String activityCategory = "Sample category";

    /**
     * The activity image source location.
     */
    private final String activityImageSrc = "srcImageSample";

    /**
     * Default constructor for the test class.
     */
    ActivitiesServiceTest() {
        // Default constructor
    }

    /**
     * Initializes {@link #sampleActivity} with default test attributes before each
     * test execution.
     */
    @BeforeEach
    void setUp() {

        // Create a sample activity entity for reuse in tests
        sampleActivity = new PersistentActivityEntity();
        sampleActivity.setTitle(activityTitle);
        sampleActivity.setDescription(activityDescription);
        sampleActivity.setStartDate(activityStartDate);
        sampleActivity.setEndDate(activityEndDate);
        sampleActivity.setCategory(activityCategory);
        sampleActivity.setImageSrc(activityImageSrc);
        // Set createdAt manually if it's set automatically in addActivity
        sampleActivity.setCreatedAt(LocalDateTime.now());
    }

    /**
     * Verifies that {@link DefaultActivitiesService#addActivity} persists and
     * returns a new activity when the title is not yet taken.
     *
     * @throws ActivityServiceException if adding the activity fails unexpectedly
     */
    @Test
    void testAddActivity() throws ActivityServiceException {
        // Arrange
        when(activityRepository.save(any(PersistentActivityEntity.class))).thenReturn(sampleActivity);
        when(activityRepository.existsById(activityTitle)).thenReturn(Boolean.FALSE);
        final MultipartFile imageFile = Mockito.mock(MultipartFile.class);

        // Act
        PersistentActivityEntity result = activitiesService.addActivity(activityTitle, activityDescription,
                activityStartDate, activityEndDate, activityCategory, imageFile);

        // Assert
        assertNotNull(result);
        assertEquals(activityTitle, result.getTitle());
        assertEquals(activityDescription, result.getDescription());
        assertEquals(activityStartDate, result.getStartDate());
        assertEquals(activityEndDate, result.getEndDate());
        assertEquals(activityCategory, result.getCategory());
        verify(activityRepository, times(1)).save(any(PersistentActivityEntity.class));
    }

    /**
     * Verifies that {@link DefaultActivitiesService#addActivity} throws
     * {@link ActivityServiceException} when an activity with the same title already
     * exists.
     *
     * @throws ActivityServiceException if an exception occurs while adding the
     *                                  activity
     */
    @Test
    void testAddActivityActivityIdExistsThrowException() throws ActivityServiceException {
        // Arrange
        when(activityRepository.existsById(activityTitle)).thenReturn(true);
        final MultipartFile imageFile = Mockito.mock(MultipartFile.class);
        // Act & Assert
        ActivityServiceException exception = assertThrows(ActivityServiceException.class, () -> {
            activitiesService.addActivity(activityTitle, activityDescription, activityStartDate, activityEndDate,
                    activityCategory, imageFile);
        });

        assertEquals("Activity with title: " + activityTitle + " already exists.", exception.getMessage());
        // Verify if the check for existing title was made.
        verify(activityRepository, times(1)).existsById(activityTitle);
    }

    /**
     * Verifies that {@link DefaultActivitiesService#addActivity} wraps an
     * {@link IOException} from {@link DefaultImageStorageService#saveImage} into an
     * {@link ActivityServiceException} without saving the entity.
     *
     * @throws ActivityServiceException if an exception occurs while adding the
     *                                  activity
     * @throws IOException              if an I/O error occurs while saving the
     *                                  image
     */
    @Test
    void testAddActivityIOExceptionThrown() throws ActivityServiceException, IOException {
        // Arrange
        when(activityRepository.existsById(activityTitle)).thenReturn(false);
        MultipartFile mockImageFile = Mockito.mock(MultipartFile.class);
        when(mockImageFile.isEmpty()).thenReturn(false);

        // Directly stub the mock to throw an exception when saveImage is called
        when(imageStorageService.saveImage(any(), any())).thenThrow(new IOException("Error saving image"));

        // Act & Assert
        ActivityServiceException exception = assertThrows(ActivityServiceException.class, () -> {
            activitiesService.addActivity(activityTitle, activityDescription, activityStartDate, activityEndDate,
                    activityCategory, mockImageFile);
        });

        assertEquals("Error saving activity image: Error saving image", exception.getMessage());
        verify(activityRepository, times(0)).save(any(PersistentActivityEntity.class));
    }

    /**
     * Verifies that {@link DefaultActivitiesService#addActivity} saves the
     * activity with a {@code null} image source when the provided
     * {@link MultipartFile} is empty.
     *
     * @throws ActivityServiceException if an exception occurs while adding the
     *                                  activity
     */
    @Test
    void testAddActivityNoImageFile() throws ActivityServiceException {
        // Arrange
        // Create a sample activity entity for reuse in tests
        final var sampleActivityNoImageSrc = new PersistentActivityEntity();
        sampleActivityNoImageSrc.setTitle(activityTitle);
        sampleActivityNoImageSrc.setDescription(activityDescription);
        sampleActivityNoImageSrc.setStartDate(activityStartDate);
        sampleActivityNoImageSrc.setEndDate(activityEndDate);
        sampleActivityNoImageSrc.setCategory(activityCategory);

        // Set createdAt manually if it's set automatically in addActivity
        sampleActivityNoImageSrc.setCreatedAt(LocalDateTime.now());

        when(activityRepository.existsById(activityTitle)).thenReturn(false); // Activity title doesn't exist
        when(activityRepository.save(any(PersistentActivityEntity.class))).thenReturn(sampleActivityNoImageSrc);
        MultipartFile emptyImageFile = Mockito.mock(MultipartFile.class);
        when(emptyImageFile.isEmpty()).thenReturn(true); // Simulating an empty image file

        // Act
        PersistentActivityEntity result = activitiesService.addActivity(activityTitle, activityDescription,
                activityStartDate, activityEndDate, activityCategory, emptyImageFile);

        // Assert
        assertNotNull(result);
        assertNull(result.getImageSrc(), "Expected imageSrc to be null when imageFile is empty.");
        assertEquals(activityTitle, result.getTitle());
        assertEquals(activityDescription, result.getDescription());
        verify(activityRepository, times(1)).save(any(PersistentActivityEntity.class)); // Ensure save was called once
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getActivityImage} wraps an
     * {@link IOException} thrown while loading the image into an
     * {@link ActivityServiceException}.
     *
     * @throws Exception if an unexpected error occurs during test execution
     */
    @Test
    void testGetActivityImageIOExceptionWhileLoadingImage() throws Exception {
        // Arrange
        String imagePath = "path/to/image.jpg";
        PersistentActivityEntity mockActivity = mock(PersistentActivityEntity.class);
        when(mockActivity.getImageSrc()).thenReturn(imagePath);
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(mockActivity));
        when(imageStorageService.loadImage(imagePath)).thenThrow(new IOException("Image loading error"));

        // Act & Assert
        ActivityServiceException exception = assertThrows(ActivityServiceException.class, () -> {
            activitiesService.getActivityImage(activityTitle);
        });

        assertEquals("Error loading activity image: Image loading error", exception.getMessage());
        verify(imageStorageService, times(1)).loadImage(imagePath);
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getActivityImage} throws
     * {@link ActivityImageNotFoundException} when the activity has a {@code null}
     * image source.
     *
     * @throws IOException if an I/O error occurs in the test setup
     */
    @Test
    void testGetActivityImageNoImageSource() throws IOException {
        // Arrange
        PersistentActivityEntity mockActivity = mock(PersistentActivityEntity.class);
        when(mockActivity.getImageSrc()).thenReturn(null);
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(mockActivity));

        // Act & Assert
        ActivityImageNotFoundException exception = assertThrows(ActivityImageNotFoundException.class, () -> {
            activitiesService.getActivityImage(activityTitle);
        });

        assertEquals("No image associated with activity: " + activityTitle, exception.getMessage());
        verify(imageStorageService, never()).loadImage(anyString());
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getActivityImage} throws
     * {@link ActivityImageNotFoundException} when the activity has an empty string
     * image source.
     *
     * @throws IOException if an I/O error occurs in the test setup
     */
    @Test
    void testGetActivityImageNoImageSourceEmpty() throws IOException {
        // Arrange
        PersistentActivityEntity mockActivity = mock(PersistentActivityEntity.class);
        when(mockActivity.getImageSrc()).thenReturn("");
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(mockActivity));

        // Act & Assert
        ActivityImageNotFoundException exception = assertThrows(ActivityImageNotFoundException.class, () -> {
            activitiesService.getActivityImage(activityTitle);
        });

        assertEquals("No image associated with activity: " + activityTitle, exception.getMessage());
        verify(imageStorageService, never()).loadImage(anyString());
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getActivityImage} throws
     * {@link ActivityImageNotFoundException} when the activity's image source is
     * {@code null}.
     *
     * @throws IOException if an I/O error occurs in the test setup
     */
    @Test
    void testGetActivityImageNoImageSourceNull() throws IOException {
        // Arrange
        PersistentActivityEntity mockActivity = mock(PersistentActivityEntity.class);
        when(mockActivity.getImageSrc()).thenReturn(null);
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(mockActivity));

        // Act & Assert
        ActivityImageNotFoundException exception = assertThrows(ActivityImageNotFoundException.class, () -> {
            activitiesService.getActivityImage(activityTitle);
        });

        assertEquals("No image associated with activity: " + activityTitle, exception.getMessage());
        verify(imageStorageService, never()).loadImage(anyString());
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getActivityImage} returns the
     * expected byte array when the activity and image file exist.
     *
     * @throws Exception if an unexpected error occurs during test execution
     */
    @Test
    void testGetActivityImageSuccess() throws Exception {
        // Arrange
        String imagePath = "path/to/image.jpg";
        byte[] imageData = "sample image data".getBytes();

        PersistentActivityEntity mockActivity = mock(PersistentActivityEntity.class);
        when(mockActivity.getImageSrc()).thenReturn(imagePath);
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(mockActivity));
        when(imageStorageService.loadImage(imagePath)).thenReturn(imageData);

        // Act
        byte[] result = activitiesService.getActivityImage(activityTitle);

        // Assert
        assertArrayEquals(imageData, result);
        verify(imageStorageService, times(1)).loadImage(imagePath);
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getActivity} throws
     * {@link ActivityServiceException} when no activity matches the given title.
     */
    @Test
    void testGetActivityNotFound() {
        // Arrange
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(ActivityServiceException.class, () -> {
            activitiesService.getActivity(activityTitle);
        });

        assertEquals("Activity with title: " + activityTitle + " not found.", exception.getMessage());
        verify(activityRepository, times(1)).findById(activityTitle);
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getActivity} returns an
     * {@link ActivityDto} matching the stored entity when found.
     *
     * @throws ActivityServiceException if retrieving the activity fails
     */
    @Test
    void testGetActivitySuccess() throws ActivityServiceException {
        // Arrange
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(sampleActivity));

        // Act
        ActivityDto result = activitiesService.getActivity(activityTitle);

        // Assert
        assertNotNull(result);
        assertEquals(sampleActivity.getTitle(), result.title());
        verify(activityRepository, times(1)).findById(activityTitle);
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getAllActivities} returns an
     * empty stream when the repository contains no activities.
     */
    @Test
    void testGetAllActivitiesNoActivities() {
        // Arrange
        when(activityRepository.findAll()).thenReturn(Collections.emptyList());

        // Act
        List<ActivityDto> result = activitiesService.getAllActivities().toList();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(activityRepository, times(1)).findAll();
    }

    /**
     * Verifies that {@link DefaultActivitiesService#getAllActivities} returns a
     * stream containing mapped {@link ActivityDto} instances when activities are
     * present.
     *
     * @throws Exception if an unexpected error occurs during test execution
     */
    @Test
    void testGetAllActivitiesSuccess() throws Exception {
        // Simulate the repository returning a list of activities
        when(activityRepository.findAll()).thenReturn(Arrays.asList(sampleActivity));

        // Mock the image retrieval
        byte[] imageData = "sample image data".getBytes();
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(sampleActivity));
        when(imageStorageService.loadImage(activityImageSrc)).thenReturn(imageData);

        // Mocks the findById method of the repository to return an Optional containing
        // activity1
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(sampleActivity));

        // Act
        Stream<ActivityDto> result = activitiesService.getAllActivities();

        // Assert
        assertNotNull(result);
        final var resultList = result.toList();

        assertEquals(1, resultList.size(), "One element in list.");
        assertEquals(sampleActivity.getTitle(), resultList.getFirst().title());
        assertEquals(sampleActivity.getCategory(), resultList.getFirst().category());
        assertEquals(sampleActivity.getEndDate(), resultList.getFirst().endDate());
        assertEquals(sampleActivity.getStartDate(), resultList.getFirst().startDate());
        assertEquals(sampleActivity.getDescription(), resultList.getFirst().description());
        result.close();
    }

    /**
     * Verifies that {@link DefaultActivitiesService#remove} throws
     * {@link ActivityNotFoundException} when no activity exists with the given
     * title.
     */
    @Test
    void testRemoveActivityNotFound() {
        // Arrange
        when(activityRepository.existsById(activityTitle)).thenReturn(false);

        // Act & Assert
        ActivityNotFoundException exception = assertThrows(ActivityNotFoundException.class, () -> {
            activitiesService.remove(activityTitle);
        });

        assertEquals("Activity with title: " + activityTitle + " not found.", exception.getMessage());
        verify(activityRepository, never()).deleteById(activityTitle);
    }

    /**
     * Verifies that {@link DefaultActivitiesService#remove} deletes an existing
     * activity by title.
     *
     * @throws Exception if an unexpected error occurs during test execution
     */
    @Test
    void testRemoveActivitySuccess() throws Exception {
        // Arrange
        when(activityRepository.findById(activityTitle)).thenReturn(Optional.of(sampleActivity));

        // Act
        activitiesService.remove(activityTitle);

        // Assert
        verify(activityRepository, times(1)).findById(activityTitle);
        verify(activityRepository, times(1)).deleteById(activityTitle);
    }
}
