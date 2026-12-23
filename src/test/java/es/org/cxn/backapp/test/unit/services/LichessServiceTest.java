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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import es.org.cxn.backapp.model.persistence.PersistentLichessAuthEntity;
import es.org.cxn.backapp.model.persistence.PersistentLichessProfileEntity;
import es.org.cxn.backapp.model.persistence.PersistentOAuthAuthorizationRequestEntity;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;
import es.org.cxn.backapp.model.persistence.user.UserProfile;
import es.org.cxn.backapp.repository.LichessAuthRepository;
import es.org.cxn.backapp.repository.LichessEntityRepository;
import es.org.cxn.backapp.repository.OAuthAuthorizationRequestRepository;
import es.org.cxn.backapp.repository.UserEntityRepository;
import es.org.cxn.backapp.service.dto.LichessProfileDto;
import es.org.cxn.backapp.service.dto.LichessSaveProfileDto;
import es.org.cxn.backapp.service.dto.LichessSaveProfileDto.SaveGameStatistics;
import es.org.cxn.backapp.service.exceptions.LichessServiceException;
import es.org.cxn.backapp.service.impl.DefaultLichessService;

/**
 * Unit test class for {@link DefaultLichessService}. This class verifies the behavior of the
 * {@link DefaultLichessService} class, including interaction with its repositories and service methods. It covers
 * different scenarios for Lichess profile management and OAuth authorization requests.
 *
 * The tests are focused on ensuring proper exception handling, data retrieval and transformation, and repository
 * interactions.
 *
 * @author Santiago Paz
 */
@ExtendWith(MockitoExtension.class)
class LichessServiceTest {

    /**
     * Minimum number of Blitz games required for a certain rating level.
     */
    private static final int BLITZ_GAMES_1 = 50;

    /**
     * Minimum number of Blitz games required for a higher rating level.
     */
    private static final int BLITZ_GAMES_2 = 70;

    /**
     * Minimum number of Bullet games required for a certain rating level.
     */
    private static final int BULLET_GAMES_1 = 30;

    /**
     * Minimum number of Bullet games required for a higher rating level.
     */
    private static final int BULLET_GAMES_2 = 40;

    /**
     * Minimum number of Classical games required for a certain rating level.
     */
    private static final int CLASSICAL_GAMES_1 = 10;

    /**
     * Minimum number of Classical games required for a higher rating level.
     */
    private static final int CLASSICAL_GAMES_2 = 20;

    /**
     * Minimum number of Rapid games required for a certain rating level.
     */
    private static final int RAPID_GAMES_1 = 25;

    /**
     * Minimum number of Rapid games required for a higher rating level.
     */
    private static final int RAPID_GAMES_2 = 30;

    /**
     * Minimum number of Puzzle games required for a certain rating level.
     */
    private static final int PUZZLE_GAMES_1 = 100;

    /**
     * Minimum number of Puzzle games required for a higher rating level.
     */
    private static final int PUZZLE_GAMES_2 = 150;

    /**
     * Rating threshold for Blitz games at level 1.
     */
    private static final int BLITZ_RATING_1 = 1500;

    /**
     * Rating threshold for Blitz games at level 2.
     */
    private static final int BLITZ_RATING_2 = 1550;

    /**
     * Rating threshold for Bullet games at level 1.
     */
    private static final int BULLET_RATING_1 = 1450;

    /**
     * Rating threshold for Bullet games at level 2.
     */
    private static final int BULLET_RATING_2 = 1480;

    /**
     * Rating threshold for Classical games at level 1.
     */
    private static final int CLASSICAL_RATING_1 = 1600;

    /**
     * Rating threshold for Classical games at level 2.
     */
    private static final int CLASSICAL_RATING_2 = 1650;

    /**
     * Rating threshold for Rapid games at level 1.
     */
    private static final int RAPID_RATING_1 = 1550;

    /**
     * Rating threshold for Rapid games at level 2.
     */
    private static final int RAPID_RATING_2 = 1600;

    /**
     * Rating threshold for Puzzle games at level 1.
     */
    private static final int PUZZLE_RATING_1 = 1200;

    /**
     * Rating threshold for Puzzle games at level 2.
     */
    private static final int PUZZLE_RATING_2 = 1250;

    /**
     * Rating deviation for Blitz games at level 1.
     */
    private static final int BLITZ_RD_1 = 30;

    /**
     * Rating deviation for Blitz games at level 2.
     */
    private static final int BLITZ_RD_2 = 20;

    /**
     * Rating deviation for Bullet games at level 1.
     */
    private static final int BULLET_RD_1 = 25;

    /**
     * Rating deviation for Bullet games at level 2.
     */
    private static final int BULLET_RD_2 = 22;

    /**
     * Rating deviation for Classical games at level 1.
     */
    private static final int CLASSICAL_RD_1 = 15;

    /**
     * Rating deviation for Classical games at level 2.
     */
    private static final int CLASSICAL_RD_2 = 12;

    /**
     * Rating deviation for Rapid games at level 1.
     */
    private static final int RAPID_RD_1 = 20;

    /**
     * Rating deviation for Rapid games at level 2.
     */
    private static final int RAPID_RD_2 = 18;

    /**
     * Rating deviation for Puzzle games at level 1.
     */
    private static final int PUZZLE_RD_1 = 10;

    /**
     * Rating deviation for Puzzle games at level 2.
     */
    private static final int PUZZLE_RD_2 = 15;

    /**
     * Progress percentage for Blitz games at level 1.
     */
    private static final int BLITZ_PROG_1 = 20;

    /**
     * Progress percentage for Blitz games at level 2.
     */
    private static final int BLITZ_PROG_2 = 30;

    /**
     * Progress percentage for Bullet games at level 1.
     */
    private static final int BULLET_PROG_1 = 10;

    /**
     * Progress percentage for Bullet games at level 2.
     */
    private static final int BULLET_PROG_2 = 15;

    /**
     * Progress percentage for Classical games at level 1.
     */
    private static final int CLASSICAL_PROG_1 = 5;

    /**
     * Progress percentage for Classical games at level 2.
     */
    private static final int CLASSICAL_PROG_2 = 10;

    /**
     * Progress percentage for Rapid games at level 1.
     */
    private static final int RAPID_PROG_1 = 15;

    /**
     * Progress percentage for Rapid games at level 2.
     */
    private static final int RAPID_PROG_2 = 20;

    /**
     * Progress percentage for Puzzle games at level 1.
     */
    private static final int PUZZLE_PROG_1 = 50;

    /**
     * Progress percentage for Puzzle games at level 2.
     */
    private static final int PUZZLE_PROG_2 = 70;

    /**
     * Blitz games at level 1 are not provisional.
     */
    private static final boolean BLITZ_PROV_1 = false;

    /**
     * Blitz games at level 2 are not provisional.
     */
    private static final boolean BLITZ_PROV_2 = false;

    /**
     * Bullet games at level 1 are provisional.
     */
    private static final boolean BULLET_PROV_1 = true;

    /**
     * Bullet games at level 2 are provisional.
     */
    private static final boolean BULLET_PROV_2 = true;

    /**
     * Classical games at level 1 are not provisional.
     */
    private static final boolean CLASSICAL_PROV_1 = false;

    /**
     * Classical games at level 2 are not provisional.
     */
    private static final boolean CLASSICAL_PROV_2 = false;

    /**
     * Rapid games at level 1 are provisional.
     */
    private static final boolean RAPID_PROV_1 = true;

    /**
     * Rapid games at level 2 are provisional.
     */
    private static final boolean RAPID_PROV_2 = true;

    /**
     * Puzzle games at level 1 are not provisional.
     */
    private static final boolean PUZZLE_PROV_1 = false;

    /**
     * Puzzle games at level 2 are not provisional.
     */
    private static final boolean PUZZLE_PROV_2 = false;

    /**
     * The {@link DefaultLichessService} instance to be tested. This service provides methods to interact with Lichess
     * data and handle authorization.
     */
    @InjectMocks
    private DefaultLichessService lichessService;

    /**
     * Mocked repository for handling Lichess authentication data.
     */
    @Mock
    private LichessAuthRepository lichessAuthRepository;

    /**
     * Mocked repository for handling OAuth authorization request data.
     */
    @Mock
    private OAuthAuthorizationRequestRepository oAuthAuthorizationRequestRepository;

    /**
     * Mocked repository for handling user entity data.
     */
    @Mock
    private UserEntityRepository userEntityRepository;

    /**
     * Mocked repository for handling Lichess entity data.
     */
    @Mock
    private LichessEntityRepository lichessEntityRepository;

    /**
     * Test instance of {@link PersistentUserEntity} to simulate a user entity.
     */
    private PersistentUserEntity userEntity;

    /**
     * Test instance of {@link PersistentLichessAuthEntity} to simulate Lichess authorization data.
     */
    private PersistentLichessAuthEntity authEntity;

    /**
     * Test instance of {@link PersistentOAuthAuthorizationRequestEntity} to simulate OAuth authorization request.
     */
    private PersistentOAuthAuthorizationRequestEntity authRequestEntity;

    /**
     * Default constructor for the test class.
     */
    LichessServiceTest() {
        // Default constructor
    }

    /**
     * Verifies that {@code getAuthToken} throws {@code LichessServiceException} when the user does not have associated
     * Lichess authentication data.
     */
    @Test
    void getAuthTokenNoLichessAuthThrowsLichessServiceException() {
        // Arrange
        String userEmail = "user@example.com";

        // Mock the getUserByEmail method to return a user entity without Lichess
        // authentication data
        userEntity = mock(PersistentUserEntity.class);
        when(userEntityRepository.findByEmail(userEmail)).thenReturn(Optional.of(userEntity));
        when(userEntity.getLichessAuth()).thenReturn(null);

        // Act & Assert
        LichessServiceException exception = assertThrows(LichessServiceException.class, () -> {
            lichessService.getAuthToken(userEmail);
        });

        // Assert that the exception message contains the expected message
        assertEquals("User with email: " + userEmail + " no have lichess auth.", exception.getMessage());
    }

    /**
     * Verifies that {@code getAuthToken} throws {@code LichessServiceException} when the user's Lichess token has
     * already expired.
     */
    @Test
    void getAuthTokenTokenExpiredThrowsLichessServiceException() {
        // Arrange
        String userEmail = "user@example.com";

        // Mock the user entity with expired authentication data
        userEntity = mock(PersistentUserEntity.class);
        PersistentLichessAuthEntity userAuth = mock(PersistentLichessAuthEntity.class);
        LocalDateTime expiredDate = LocalDateTime.now().minusDays(1); // Expired token
        when(userEntityRepository.findByEmail(userEmail)).thenReturn(Optional.of(userEntity));
        when(userEntity.getLichessAuth()).thenReturn(userAuth);
        when(userAuth.getExpirationDate()).thenReturn(expiredDate);

        // Act & Assert
        LichessServiceException exception = assertThrows(LichessServiceException.class, () -> {
            lichessService.getAuthToken(userEmail);
        });

        // Assert that the exception message contains the expected message about
        // expiration
        assertTrue(exception.getMessage().contains("Token is expired."));
        assertTrue(exception.getMessage().contains(expiredDate.toString()));
    }

    /**
     * Verifies that {@code getAuthToken} returns the access token when the user has a non-expired Lichess
     * authentication token.
     *
     * @throws LichessServiceException if retrieving the token fails unexpectedly
     */
    @Test
    void getAuthTokenValidTokenReturnsAccessToken() throws LichessServiceException {
        // Arrange
        String userEmail = "user@example.com";
        String expectedToken = "valid-access-token";

        // Mock the user entity with valid authentication data
        userEntity = mock(PersistentUserEntity.class);
        PersistentLichessAuthEntity userAuth = mock(PersistentLichessAuthEntity.class);
        LocalDateTime validExpirationDate = LocalDateTime.now().plusDays(1); // Valid expiration date (in the future)

        // Set up mock behavior for repositories and the user authentication
        when(userEntityRepository.findByEmail(userEmail)).thenReturn(Optional.of(userEntity));
        when(userEntity.getLichessAuth()).thenReturn(userAuth);
        when(userAuth.getExpirationDate()).thenReturn(validExpirationDate);
        when(userAuth.getAccessToken()).thenReturn(expectedToken);

        // Act
        String actualToken = lichessService.getAuthToken(userEmail);

        // Assert
        assertEquals(expectedToken, actualToken, "The access token returned should be the expected one.");
    }

    /**
     * Initializes test user, Lichess auth, and OAuth request fixtures before each test.
     */
    @BeforeEach
    void setUp() {
        userEntity = new PersistentUserEntity();
        userEntity.setDni("12345678");
        userEntity.setEmail("test@example.com");
        UserProfile profile = new UserProfile();

        profile.setName("Test");
        profile.setFirstSurname("User");
        profile.setSecondSurname("Example");
        userEntity.setProfile(profile);
        authEntity = new PersistentLichessAuthEntity();
        authEntity.setAccessToken("token123");
        authEntity.setExpirationDate(LocalDateTime.now().plusHours(1));
        authEntity.setUserDni(userEntity.getDni());

        authRequestEntity = new PersistentOAuthAuthorizationRequestEntity();
        authRequestEntity.setUserDni(userEntity.getDni());
        authRequestEntity.setCodeVerifier("verifier123");
    }

    /**
     * Verifies that {@code getCodeVerifier} returns the stored code verifier when both the user and the OAuth
     * authorization request exist.
     *
     * @throws LichessServiceException if retrieving the code verifier fails unexpectedly
     */
    @Test
    void testGetCodeVerifierSuccess() throws LichessServiceException {
        when(userEntityRepository.findByEmail(userEntity.getEmail())).thenReturn(Optional.of(userEntity));
        when(oAuthAuthorizationRequestRepository.findById(userEntity.getDni()))
                .thenReturn(Optional.of(authRequestEntity));

        String codeVerifier = lichessService.getCodeVerifier(userEntity.getEmail());

        assertEquals("verifier123", codeVerifier);
        verify(userEntityRepository).findByEmail(userEntity.getEmail());
        verify(oAuthAuthorizationRequestRepository).findById(userEntity.getDni());
    }

    /**
     * Verifies that {@code getCodeVerifier} throws {@code LichessServiceException} when the user exists but has no
     * pending OAuth authorization request.
     */
    @Test
    void testGetCodeVerifierThrowsExceptionWhenOAuthRequestNotFound() {
        String userEmail = "email1@email.es";

        // Mocking a user entity
        PersistentUserEntity usrEntity = new PersistentUserEntity();
        usrEntity.setDni("123456");
        usrEntity.setEmail(userEmail);

        // Mocking the repository to return a valid user
        when(userEntityRepository.findByEmail(userEmail)).thenReturn(Optional.of(usrEntity));

        // Mocking the oAuthAuthorizationRequestRepository to return an empty Optional
        when(oAuthAuthorizationRequestRepository.findById(usrEntity.getDni())).thenReturn(Optional.empty());

        // Act & Assert
        LichessServiceException exception = assertThrows(LichessServiceException.class, () -> {
            lichessService.getCodeVerifier(userEmail);
        });

        // Assert that the exception contains the correct message
        assertEquals("User with dni: 123456 no have OAuthRequest.", exception.getMessage());
    }

    /**
     * Verifies that {@code getCodeVerifier} throws {@code LichessServiceException} when no user is found for the given
     * email.
     */
    @Test
    void testGetCodeVerifierUserNotFound() {
        when(userEntityRepository.findByEmail(userEntity.getEmail())).thenReturn(Optional.empty());

        LichessServiceException thrown = assertThrows(LichessServiceException.class,
                () -> lichessService.getCodeVerifier(userEntity.getEmail()));

        assertEquals("User with email: test@example.com not found.", thrown.getMessage());
    }

    /**
     * Verifies that {@code getLichessProfile} returns default zeroed rating stats when no stored Lichess profile exists
     * for the user.
     *
     * @throws LichessServiceException if retrieving the profile fails unexpectedly
     */
    @Test
    void testGetLichessProfileProfileDoesNotExist() throws LichessServiceException {
        // Arrange
        String userEmail = "test@example.com";
        String userDni = userEntity.getDni();

        // Mocking
        when(userEntityRepository.findByEmail(userEmail)).thenReturn(Optional.of(userEntity));
        when(lichessEntityRepository.findById(userDni)).thenReturn(Optional.empty());

        // Act
        LichessProfileDto result = lichessService.getLichessProfile(userEmail);

        // Assert
        assertNotNull(result);
        // Only assert games
        assertEquals(0, result.blitz().games());
        assertEquals(0, result.blitz().rating());
        assertEquals(0, result.bullet().games());
        assertEquals(0, result.bullet().rating());
        assertEquals(0, result.classical().games());
        assertEquals(0, result.classical().rating());
        assertEquals(0, result.rapid().games());
        assertEquals(0, result.rapid().rating());
        assertEquals(0, result.puzzle().games());
        assertEquals(0, result.puzzle().rating());
    }

    /**
     * Verifies that {@code getLichessProfile} maps and returns the stored Lichess profile data when a profile exists
     * for the user.
     *
     * @throws LichessServiceException if retrieving the profile fails unexpectedly
     */
    @Test
    void testGetLichessProfileProfileExists() throws LichessServiceException {
        // Arrange
        String userEmail = "test@example.com";
        String userDni = userEntity.getDni();

        // Constants for test values
        final String profileId = "profileId";
        final String username = "testUser";
        final int blitzGames = 10;
        final int blitzRating = 1500;
        final int blitzRd = 30;
        final int blitzProg = 0;
        final boolean blitzProv = false;

        // Create a mock Lichess profile entity
        PersistentLichessProfileEntity lichessProfileEntity = new PersistentLichessProfileEntity();
        lichessProfileEntity.setIdentifier(profileId);
        lichessProfileEntity.setUsername(username);
        lichessProfileEntity.setUpdatedAt(LocalDateTime.now());
        lichessProfileEntity.setBlitzGames(blitzGames);
        lichessProfileEntity.setBlitzRating(blitzRating);
        lichessProfileEntity.setBlitzRd(blitzRd);
        lichessProfileEntity.setBlitzProg(blitzProg);
        lichessProfileEntity.setBlitzProv(blitzProv);

        // Mocking
        when(userEntityRepository.findByEmail(userEmail)).thenReturn(Optional.of(userEntity));
        when(lichessEntityRepository.findById(userDni)).thenReturn(Optional.of(lichessProfileEntity));

        // Act
        LichessProfileDto result = lichessService.getLichessProfile(userEmail);

        // Assert
        assertNotNull(result);
        assertEquals(lichessProfileEntity.getUsername(), result.username());
        assertEquals(lichessProfileEntity.getUpdatedAt(), result.updatedAt());
        assertEquals(blitzGames, result.blitz().games());
        assertEquals(blitzRating, result.blitz().rating());
    }

    /**
     * Verifies that {@code getLichessProfiles} returns all stored Lichess profiles mapped to {@code LichessProfileDto}
     * instances along with their associated user profiles.
     */
    @Test
    void testGetLichessProfiles() {
        // Given
        final String firstDni = "123456";
        final String secondDni = "654321";
        final int yearOfBirth = 1991;
        final int monthOfBirth = 2;
        final int dayOfBirth = 4;

        final PersistentLichessProfileEntity profile1 = createLichessProfileEntity(
                firstDni, "lichessId1", "user1",
                BLITZ_GAMES_1, BLITZ_RATING_1, BLITZ_RD_1, BLITZ_PROG_1, BLITZ_PROV_1,
                BULLET_GAMES_1, BULLET_RATING_1, BULLET_RD_1, BULLET_PROG_1, BULLET_PROV_1,
                CLASSICAL_GAMES_1, CLASSICAL_RATING_1, CLASSICAL_RD_1, CLASSICAL_PROG_1, CLASSICAL_PROV_1,
                RAPID_GAMES_1, RAPID_RATING_1, RAPID_RD_1, RAPID_PROG_1, RAPID_PROV_1,
                PUZZLE_GAMES_1, PUZZLE_RATING_1, PUZZLE_RD_1, PUZZLE_PROG_1, PUZZLE_PROV_1);

        final PersistentLichessProfileEntity profile2 = createLichessProfileEntity(
                secondDni, "lichessId2", "user2",
                BLITZ_GAMES_2, BLITZ_RATING_2, BLITZ_RD_2, BLITZ_PROG_2, BLITZ_PROV_2,
                BULLET_GAMES_2, BULLET_RATING_2, BULLET_RD_2, BULLET_PROG_2, BULLET_PROV_2,
                CLASSICAL_GAMES_2, CLASSICAL_RATING_2, CLASSICAL_RD_2, CLASSICAL_PROG_2, CLASSICAL_PROV_2,
                RAPID_GAMES_2, RAPID_RATING_2, RAPID_RD_2, RAPID_PROG_2, RAPID_PROV_2,
                PUZZLE_GAMES_2, PUZZLE_RATING_2, PUZZLE_RD_2, PUZZLE_PROG_2, PUZZLE_PROV_2);

        when(lichessEntityRepository.findAll()).thenReturn(List.of(profile1, profile2));

        final LocalDate birthDate = LocalDate.of(yearOfBirth, monthOfBirth, dayOfBirth);

        final PersistentUserEntity userEntity1 = createUserEntity(
                firstDni, "User name", "first surname", "second surname", birthDate);

        final PersistentUserEntity userEntity2 = createUserEntity(
                secondDni, "User name2", "first surname2", "second surname2", birthDate);

        when(userEntityRepository.findByDni(firstDni)).thenReturn(Optional.of(userEntity1));
        when(userEntityRepository.findByDni(secondDni)).thenReturn(Optional.of(userEntity2));

        // When
        final List<LichessProfileDto> result = lichessService.getLichessProfiles();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());

        verify(lichessEntityRepository).findAll();
        verify(userEntityRepository).findByDni(firstDni);
        verify(userEntityRepository).findByDni(secondDni);
    }

    /**
     * Creates a Lichess profile entity with the specified game statistics.
     *
     * @param dni             the user's DNI
     * @param identifier      the Lichess profile identifier
     * @param username        the Lichess username
     * @param blitzGames      the number of blitz games
     * @param blitzRating     the blitz rating
     * @param blitzRd         the blitz rating deviation
     * @param blitzProg       the blitz progress
     * @param blitzProv       whether the blitz rating is provisional
     * @param bulletGames     the number of bullet games
     * @param bulletRating    the bullet rating
     * @param bulletRd        the bullet rating deviation
     * @param bulletProg      the bullet progress
     * @param bulletProv      whether the bullet rating is provisional
     * @param classicalGames  the number of classical games
     * @param classicalRating the classical rating
     * @param classicalRd     the classical rating deviation
     * @param classicalProg   the classical progress
     * @param classicalProv   whether the classical rating is provisional
     * @param rapidGames      the number of rapid games
     * @param rapidRating     the rapid rating
     * @param rapidRd         the rapid rating deviation
     * @param rapidProg       the rapid progress
     * @param rapidProv       whether the rapid rating is provisional
     * @param puzzleGames     the number of puzzle games
     * @param puzzleRating    the puzzle rating
     * @param puzzleRd        the puzzle rating deviation
     * @param puzzleProg      the puzzle progress
     * @param puzzleProv      whether the puzzle rating is provisional
     * @return the configured Lichess profile entity
     */
    private PersistentLichessProfileEntity createLichessProfileEntity(
            final String dni,
            final String identifier,
            final String username,
            final int blitzGames,
            final int blitzRating,
            final int blitzRd,
            final int blitzProg,
            final boolean blitzProv,
            final int bulletGames,
            final int bulletRating,
            final int bulletRd,
            final int bulletProg,
            final boolean bulletProv,
            final int classicalGames,
            final int classicalRating,
            final int classicalRd,
            final int classicalProg,
            final boolean classicalProv,
            final int rapidGames,
            final int rapidRating,
            final int rapidRd,
            final int rapidProg,
            final boolean rapidProv,
            final int puzzleGames,
            final int puzzleRating,
            final int puzzleRd,
            final int puzzleProg,
            final boolean puzzleProv) {

        final PersistentLichessProfileEntity profile = new PersistentLichessProfileEntity();

        profile.setUserDni(dni);
        profile.setIdentifier(identifier);
        profile.setUsername(username);

        profile.setBlitzGames(blitzGames);
        profile.setBlitzRating(blitzRating);
        profile.setBlitzRd(blitzRd);
        profile.setBlitzProg(blitzProg);
        profile.setBlitzProv(blitzProv);

        profile.setBulletGames(bulletGames);
        profile.setBulletRating(bulletRating);
        profile.setBulletRd(bulletRd);
        profile.setBulletProg(bulletProg);
        profile.setBulletProv(bulletProv);

        profile.setClassicalGames(classicalGames);
        profile.setClassicalRating(classicalRating);
        profile.setClassicalRd(classicalRd);
        profile.setClassicalProg(classicalProg);
        profile.setClassicalProv(classicalProv);

        profile.setRapidGames(rapidGames);
        profile.setRapidRating(rapidRating);
        profile.setRapidRd(rapidRd);
        profile.setRapidProg(rapidProg);
        profile.setRapidProv(rapidProv);

        profile.setPuzzleGames(puzzleGames);
        profile.setPuzzleRating(puzzleRating);
        profile.setPuzzleRd(puzzleRd);
        profile.setPuzzleProg(puzzleProg);
        profile.setPuzzleProv(puzzleProv);

        profile.setUpdatedAt(LocalDateTime.now());

        return profile;
    }

    /**
     * Creates a user entity with the specified profile information.
     *
     * @param dni           the user's DNI
     * @param name          the user's name
     * @param firstSurname  the user's first surname
     * @param secondSurname the user's second surname
     * @param birthDate     the user's birth date
     * @return the configured user entity
     */
    private PersistentUserEntity createUserEntity(
            final String dni,
            final String name,
            final String firstSurname,
            final String secondSurname,
            final LocalDate birthDate) {

        final UserProfile profile = new UserProfile();
        profile.setName(name);
        profile.setFirstSurname(firstSurname);
        profile.setSecondSurname(secondSurname);
        profile.setBirthDate(birthDate);
        profile.setGender("Male");

        final PersistentUserEntity createdUserEntity = new PersistentUserEntity();
        createdUserEntity.setDni(dni);
        createdUserEntity.setProfile(profile);

        return createdUserEntity;
    }

    /**
     * Verifies that {@code getLichessProfile} throws {@code LichessServiceException} when no user matches the given
     * email address.
     */
    @Test
    void testGetLichessProfileUserNotFound() {
        when(userEntityRepository.findByEmail(userEntity.getEmail())).thenReturn(Optional.empty());

        LichessServiceException thrown = assertThrows(LichessServiceException.class,
                () -> lichessService.getLichessProfile(userEntity.getEmail()));

        assertEquals("User with email: test@example.com not found.", thrown.getMessage());
    }

    /**
     * Verifies that {@code saveAuthToken} persists the Lichess authentication token and updates the associated user
     * entity when the user exists.
     *
     * @throws LichessServiceException if saving the token fails unexpectedly
     */
    @Test
    void testSaveAuthTokenSuccess() throws LichessServiceException {
        when(userEntityRepository.findByEmail(userEntity.getEmail())).thenReturn(Optional.of(userEntity));

        lichessService.saveAuthToken("Bearer", "token123", LocalDateTime.now().plusHours(1), userEntity.getEmail());

        verify(lichessAuthRepository).save(any(PersistentLichessAuthEntity.class));
        verify(userEntityRepository).save(userEntity);
    }

    /**
     * Verifies that {@code saveAuthToken} throws {@code LichessServiceException} when no user is found for the provided
     * email.
     */
    @Test
    void testSaveAuthTokenUserNotFound() {
        when(userEntityRepository.findByEmail(userEntity.getEmail())).thenReturn(Optional.empty());

        LichessServiceException thrown = assertThrows(LichessServiceException.class, () -> lichessService
                .saveAuthToken("Bearer", "token123", LocalDateTime.now().plusHours(1), userEntity.getEmail()));

        assertEquals("User with email: test@example.com not found.", thrown.getMessage());
    }

    /**
     * Verifies that {@code saveLichessProfile} maps statistics from the request DTO and persists the Lichess profile
     * entity when the user exists.
     *
     * @throws LichessServiceException if saving the profile fails unexpectedly
     */
    @Test
    void testSaveLichessProfileSuccess() throws LichessServiceException {
        // Given
        final SaveGameStatistics blitzStats = new SaveGameStatistics(10, 1500, 30, 0, false);
        final SaveGameStatistics bulletStats = new SaveGameStatistics(20, 1400, 40, 0, false);
        final SaveGameStatistics classicalStats = new SaveGameStatistics(30, 1600, 50, 0, false);
        final SaveGameStatistics rapidStats = new SaveGameStatistics(40, 1300, 60, 0, false);
        final SaveGameStatistics puzzleStats = new SaveGameStatistics(50, 1200, 70, 0, false);

        final LichessSaveProfileDto dto = new LichessSaveProfileDto(
                "test@example.com",
                "profileId",
                "testUser",
                LocalDateTime.now(),
                blitzStats,
                bulletStats,
                classicalStats,
                rapidStats,
                puzzleStats);

        when(userEntityRepository.findByEmail(userEntity.getEmail()))
                .thenReturn(Optional.of(userEntity));

        when(lichessEntityRepository.save(any(PersistentLichessProfileEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        final PersistentLichessProfileEntity result = lichessService.saveLichessProfile(dto);

        // Then
        assertNotNull(result);
        assertEquals("profileId", result.getIdentifier());
        assertEquals("testUser", result.getUsername());
        assertEquals(userEntity.getDni(), result.getUserDni());

        assertLichessStatistics(result, blitzStats, bulletStats, classicalStats, rapidStats, puzzleStats);

        verify(userEntityRepository).findByEmail(userEntity.getEmail());
        verify(lichessEntityRepository).save(any(PersistentLichessProfileEntity.class));
    }

    /**
     * Verifies that all game statistics are correctly mapped to the Lichess profile.
     *
     * @param profile        the Lichess profile entity to verify
     * @param blitzStats     the expected blitz statistics
     * @param bulletStats    the expected bullet statistics
     * @param classicalStats the expected classical statistics
     * @param rapidStats     the expected rapid statistics
     * @param puzzleStats    the expected puzzle statistics
     */
    private void assertLichessStatistics(
            final PersistentLichessProfileEntity profile,
            final SaveGameStatistics blitzStats,
            final SaveGameStatistics bulletStats,
            final SaveGameStatistics classicalStats,
            final SaveGameStatistics rapidStats,
            final SaveGameStatistics puzzleStats) {

        assertEquals(blitzStats.games(), profile.getBlitzGames());
        assertEquals(blitzStats.rating(), profile.getBlitzRating());

        assertEquals(bulletStats.games(), profile.getBulletGames());
        assertEquals(bulletStats.rating(), profile.getBulletRating());

        assertEquals(classicalStats.games(), profile.getClassicalGames());
        assertEquals(classicalStats.rating(), profile.getClassicalRating());

        assertEquals(rapidStats.games(), profile.getRapidGames());
        assertEquals(rapidStats.rating(), profile.getRapidRating());

        assertEquals(puzzleStats.games(), profile.getPuzzleGames());
        assertEquals(puzzleStats.rating(), profile.getPuzzleRating());
    }

    /**
     * Verifies that {@code saveLichessProfile} throws {@code LichessServiceException} when no user exists for the email
     * specified in the profile DTO.
     */
    @Test
    void testSaveLichessProfileUserNotFound() {
        LichessSaveProfileDto dto = new LichessSaveProfileDto("test@example.com", "profileId", "testUser",
                LocalDateTime.now(), null, null, null, null, null);

        when(userEntityRepository.findByEmail(dto.userEmail())).thenReturn(Optional.empty());

        LichessServiceException thrown = assertThrows(LichessServiceException.class,
                () -> lichessService.saveLichessProfile(dto));

        assertEquals("User with email: test@example.com not found.", thrown.getMessage());
    }

    /**
     * Verifies that {@code saveOAuthRequest} creates and persists an OAuth authorization request and updates the user
     * entity when the user exists.
     *
     * @throws LichessServiceException if saving the OAuth request fails unexpectedly
     */
    @Test
    void testSaveOAuthRequestSuccess() throws LichessServiceException {
        // Create a sample PersistentOAuthAuthorizationRequestEntity
        final var oAuthAuthorizationRequestEntity = new PersistentOAuthAuthorizationRequestEntity();
        oAuthAuthorizationRequestEntity.setUserDni(userEntity.getDni());
        oAuthAuthorizationRequestEntity.setCodeVerifier("verifier123");
        oAuthAuthorizationRequestEntity.setCreatedAt(LocalDateTime.now());
        oAuthAuthorizationRequestEntity.setState("tmpState");

        // Mock the user repository to return the user entity
        when(userEntityRepository.findByEmail(userEntity.getEmail())).thenReturn(Optional.of(userEntity));

        // Mock the OAuth request repository to return the request entity when saved
        when(oAuthAuthorizationRequestRepository.save(any(PersistentOAuthAuthorizationRequestEntity.class)))
                .thenReturn(oAuthAuthorizationRequestEntity);
        // Mock the OAuth request repository to return the request entity when saved
        when(userEntityRepository.save(any(PersistentUserEntity.class))).thenReturn(userEntity);

        // Call the service method
        PersistentOAuthAuthorizationRequestEntity savedRequest = lichessService.saveOAuthRequest(userEntity.getEmail(),
                "verifier123");

        // Assertions to verify the request was saved correctly
        assertNotNull(savedRequest);
        assertEquals(oAuthAuthorizationRequestEntity.getCodeVerifier(), savedRequest.getCodeVerifier());
        assertEquals(oAuthAuthorizationRequestEntity.getUserDni(), savedRequest.getUserDni());

        // Verify interactions with the repositories
        verify(oAuthAuthorizationRequestRepository).save(any(PersistentOAuthAuthorizationRequestEntity.class));
        verify(userEntityRepository).save(userEntity);
    }

    /**
     * Verifies that {@code saveOAuthRequest} throws {@code LichessServiceException} when no user is found for the given
     * email.
     */
    @Test
    void testSaveOAuthRequestUserNotFound() {
        when(userEntityRepository.findByEmail(userEntity.getEmail())).thenReturn(Optional.empty());

        LichessServiceException thrown = assertThrows(LichessServiceException.class,
                () -> lichessService.saveOAuthRequest(userEntity.getEmail(), "verifier123"));

        assertEquals("User with email: test@example.com not found.", thrown.getMessage());
    }

}
