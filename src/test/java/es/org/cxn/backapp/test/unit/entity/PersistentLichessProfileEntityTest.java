package es.org.cxn.backapp.test.unit.entity;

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
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.org.cxn.backapp.model.persistence.PersistentLichessProfileEntity;

/**
 * Unit tests for {@link PersistentLichessProfileEntity}.
 *
 * <p>
 * Verifies initial null field values, explicit null assignment, and getter and
 * setter accessors for profile metadata and Blitz, Bullet, Classical, Puzzle,
 * and Rapid statistics.
 * </p>
 *
 * @see PersistentLichessProfileEntity
 */
class PersistentLichessProfileEntityTest {
    /**
     * The number of games played in the Blitz category.
     */
    private static final int BLITZ_GAMES = 100;

    /**
     * The progress value for Blitz games.
     */
    private static final int BLITZ_PROG = 20;

    /**
     * Indicates if Blitz games are provisional.
     */
    private static final boolean BLITZ_PROV = true;

    /**
     * The rating of the user in Blitz games.
     */
    private static final int BLITZ_RATING = 1800;

    /**
     * The rating deviation (RD) for Blitz games.
     */
    private static final int BLITZ_RD = 50;

    /**
     * The number of games played in the Bullet category.
     */
    private static final int BULLET_GAMES = 200;

    /**
     * The progress value for Bullet games.
     */
    private static final int BULLET_PROG = 15;

    /**
     * Indicates if Bullet games are provisional.
     */
    private static final boolean BULLET_PROV = false;

    /**
     * The rating of the user in Bullet games.
     */
    private static final int BULLET_RATING = 2000;

    /**
     * The rating deviation (RD) for Bullet games.
     */
    private static final int BULLET_RD = 30;

    /**
     * The number of games played in the Classical category.
     */
    private static final int CLASSICAL_GAMES = 150;

    /**
     * The progress value for Classical games.
     */
    private static final int CLASSICAL_PROG = 25;

    /**
     * Indicates if Classical games are provisional.
     */
    private static final boolean CLASSICAL_PROV = true;

    /**
     * The rating of the user in Classical games.
     */
    private static final int CLASSICAL_RATING = 1500;

    /**
     * The rating deviation (RD) for Classical games.
     */
    private static final int CLASSICAL_RD = 40;

    /**
     * The number of games played in the Puzzle category.
     */
    private static final int PUZZLE_GAMES = 120;

    /**
     * The progress value for Puzzle games.
     */
    private static final int PUZZLE_PROG = 30;

    /**
     * Indicates if Puzzle games are provisional.
     */
    private static final boolean PUZZLE_PROV = true;

    /**
     * The rating of the user in Puzzle games.
     */
    private static final int PUZZLE_RATING = 2000;

    /**
     * The rating deviation (RD) for Puzzle games.
     */
    private static final int PUZZLE_RD = 55;

    /**
     * The number of games played in the Rapid category.
     */
    private static final int RAPID_GAMES = 80;

    /**
     * The progress value for Rapid games.
     */
    private static final int RAPID_PROG = 10;

    /**
     * Indicates if Rapid games are provisional.
     */
    private static final boolean RAPID_PROV = false;

    /**
     * The rating of the user in Rapid games.
     */
    private static final int RAPID_RATING = 1700;

    /**
     * The rating deviation (RD) for Rapid games.
     */
    private static final int RAPID_RD = 60;

    /**
     * The test identifier for the Lichess profile.
     */
    private static final String TEST_ID = "lichess123";

    /**
     * The user's DNI (document number) for testing purposes.
     */
    private static final String USER_DNI = "12345678A";

    /**
     * The username of the user for testing purposes.
     */
    private static final String USERNAME = "chessMaster";

    /**
     * The Lichess profile entity under test.
     */
    private PersistentLichessProfileEntity profile;

    /**
     * Default constructor for the test class.
     */
    PersistentLichessProfileEntityTest() {
        // Default constructor
    }

    /**
     * Initializes a fresh {@link PersistentLichessProfileEntity} before each test.
     */
    @BeforeEach
    public void setUp() {
        profile = new PersistentLichessProfileEntity();
    }

    /**
     * Verifies that a newly instantiated {@link PersistentLichessProfileEntity}
     * starts with {@code null} values for key profile fields.
     */
    @Test
    void testNullValues() {
        assertNull(profile.getUserDni());
        assertNull(profile.getUsername());
        assertNull(profile.getBlitzGames());
        assertNull(profile.getBlitzRating());
        assertNull(profile.getUpdatedAt());
    }

    // Blitz statistics tests

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBlitzGames(Integer)} and
     * {@link PersistentLichessProfileEntity#getBlitzGames()}.
     */
    @Test
    void testSetAndGetBlitzGames() {
        profile.setBlitzGames(BLITZ_GAMES);
        assertEquals(BLITZ_GAMES, profile.getBlitzGames());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBlitzProg(Integer)} and
     * {@link PersistentLichessProfileEntity#getBlitzProg()}.
     */
    @Test
    void testSetAndGetBlitzProg() {
        profile.setBlitzProg(BLITZ_PROG);
        assertEquals(BLITZ_PROG, profile.getBlitzProg());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBlitzProv(Boolean)} and
     * {@link PersistentLichessProfileEntity#isBlitzProv()}.
     */
    @Test
    void testSetAndGetBlitzProv() {
        profile.setBlitzProv(BLITZ_PROV);
        assertEquals(BLITZ_PROV, profile.isBlitzProv());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBlitzRating(Integer)} and
     * {@link PersistentLichessProfileEntity#getBlitzRating()}.
     */
    @Test
    void testSetAndGetBlitzRating() {
        profile.setBlitzRating(BLITZ_RATING);
        assertEquals(BLITZ_RATING, profile.getBlitzRating());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBlitzRd(Integer)} and
     * {@link PersistentLichessProfileEntity#getBlitzRd()}.
     */
    @Test
    void testSetAndGetBlitzRd() {
        profile.setBlitzRd(BLITZ_RD);
        assertEquals(BLITZ_RD, profile.getBlitzRd());
    }

    // Bullet statistics tests

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBulletGames(Integer)} and
     * {@link PersistentLichessProfileEntity#getBulletGames()}.
     */
    @Test
    void testSetAndGetBulletGames() {
        profile.setBulletGames(BULLET_GAMES);
        assertEquals(BULLET_GAMES, profile.getBulletGames());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBulletProg(Integer)} and
     * {@link PersistentLichessProfileEntity#getBulletProg()}.
     */
    @Test
    void testSetAndGetBulletProg() {
        profile.setBulletProg(BULLET_PROG);
        assertEquals(BULLET_PROG, profile.getBulletProg());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBulletProv(Boolean)} and
     * {@link PersistentLichessProfileEntity#isBulletProv()}.
     */
    @Test
    void testSetAndGetBulletProv() {
        profile.setBulletProv(BULLET_PROV);
        assertEquals(BULLET_PROV, profile.isBulletProv());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBulletRating(Integer)} and
     * {@link PersistentLichessProfileEntity#getBulletRating()}.
     */
    @Test
    void testSetAndGetBulletRating() {
        profile.setBulletRating(BULLET_RATING);
        assertEquals(BULLET_RATING, profile.getBulletRating());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setBulletRd(Integer)} and
     * {@link PersistentLichessProfileEntity#getBulletRd()}.
     */
    @Test
    void testSetAndGetBulletRd() {
        profile.setBulletRd(BULLET_RD);
        assertEquals(BULLET_RD, profile.getBulletRd());
    }

    // Classical statistics tests

    /**
     * Verifies {@link PersistentLichessProfileEntity#setClassicalGames(Integer)}
     * and
     * {@link PersistentLichessProfileEntity#getClassicalGames()}.
     */
    @Test
    void testSetAndGetClassicalGames() {
        profile.setClassicalGames(CLASSICAL_GAMES);
        assertEquals(CLASSICAL_GAMES, profile.getClassicalGames());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setClassicalProg(Integer)} and
     * {@link PersistentLichessProfileEntity#getClassicalProg()}.
     */
    @Test
    void testSetAndGetClassicalProg() {
        profile.setClassicalProg(CLASSICAL_PROG);
        assertEquals(CLASSICAL_PROG, profile.getClassicalProg());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setClassicalProv(Boolean)} and
     * {@link PersistentLichessProfileEntity#isClassicalProv()}.
     */
    @Test
    void testSetAndGetClassicalProv() {
        profile.setClassicalProv(CLASSICAL_PROV);
        assertEquals(CLASSICAL_PROV, profile.isClassicalProv());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setClassicalRating(Integer)}
     * and
     * {@link PersistentLichessProfileEntity#getClassicalRating()}.
     */
    @Test
    void testSetAndGetClassicalRating() {
        profile.setClassicalRating(CLASSICAL_RATING);
        assertEquals(CLASSICAL_RATING, profile.getClassicalRating());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setClassicalRd(Integer)} and
     * {@link PersistentLichessProfileEntity#getClassicalRd()}.
     */
    @Test
    void testSetAndGetClassicalRd() {
        profile.setClassicalRd(CLASSICAL_RD);
        assertEquals(CLASSICAL_RD, profile.getClassicalRd());
    }

    // Test the setId() and getId() methods

    /**
     * Verifies {@link PersistentLichessProfileEntity#setIdentifier(String)} and
     * {@link PersistentLichessProfileEntity#getIdentifier()}.
     */
    @Test
    void testSetAndGetId() {
        profile.setIdentifier(TEST_ID);
        assertEquals(TEST_ID, profile.getIdentifier(), "The retrieved ID should match the set ID.");
    }

    // Puzzle statistics tests

    /**
     * Verifies {@link PersistentLichessProfileEntity#setPuzzleGames(Integer)} and
     * {@link PersistentLichessProfileEntity#getPuzzleGames()}.
     */
    @Test
    void testSetAndGetPuzzleGames() {
        profile.setPuzzleGames(PUZZLE_GAMES);
        assertEquals(PUZZLE_GAMES, profile.getPuzzleGames());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setPuzzleProg(Integer)} and
     * {@link PersistentLichessProfileEntity#getPuzzleProg()}.
     */
    @Test
    void testSetAndGetPuzzleProg() {
        profile.setPuzzleProg(PUZZLE_PROG);
        assertEquals(PUZZLE_PROG, profile.getPuzzleProg());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setPuzzleProv(Boolean)} and
     * {@link PersistentLichessProfileEntity#isPuzzleProv()}.
     */
    @Test
    void testSetAndGetPuzzleProv() {
        profile.setPuzzleProv(PUZZLE_PROV);
        assertEquals(PUZZLE_PROV, profile.isPuzzleProv());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setPuzzleRating(Integer)} and
     * {@link PersistentLichessProfileEntity#getPuzzleRating()}.
     */
    @Test
    void testSetAndGetPuzzleRating() {
        profile.setPuzzleRating(PUZZLE_RATING);
        assertEquals(PUZZLE_RATING, profile.getPuzzleRating());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setPuzzleRd(Integer)} and
     * {@link PersistentLichessProfileEntity#getPuzzleRd()}.
     */
    @Test
    void testSetAndGetPuzzleRd() {
        profile.setPuzzleRd(PUZZLE_RD);
        assertEquals(PUZZLE_RD, profile.getPuzzleRd());
    }

    // Rapid statistics tests

    /**
     * Verifies {@link PersistentLichessProfileEntity#setRapidGames(Integer)} and
     * {@link PersistentLichessProfileEntity#getRapidGames()}.
     */
    @Test
    void testSetAndGetRapidGames() {
        profile.setRapidGames(RAPID_GAMES);
        assertEquals(RAPID_GAMES, profile.getRapidGames());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setRapidProg(Integer)} and
     * {@link PersistentLichessProfileEntity#getRapidProg()}.
     */
    @Test
    void testSetAndGetRapidProg() {
        profile.setRapidProg(RAPID_PROG);
        assertEquals(RAPID_PROG, profile.getRapidProg());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setRapidProv(Boolean)} and
     * {@link PersistentLichessProfileEntity#isRapidProv()}.
     */
    @Test
    void testSetAndGetRapidProv() {
        profile.setRapidProv(RAPID_PROV);
        assertEquals(RAPID_PROV, profile.isRapidProv());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setRapidRating(Integer)} and
     * {@link PersistentLichessProfileEntity#getRapidRating()}.
     */
    @Test
    void testSetAndGetRapidRating() {
        profile.setRapidRating(RAPID_RATING);
        assertEquals(RAPID_RATING, profile.getRapidRating());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setRapidRd(Integer)} and
     * {@link PersistentLichessProfileEntity#getRapidRd()}.
     */
    @Test
    void testSetAndGetRapidRd() {
        profile.setRapidRd(RAPID_RD);
        assertEquals(RAPID_RD, profile.getRapidRd());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setUpdatedAt(LocalDateTime)}
     * and {@link PersistentLichessProfileEntity#getUpdatedAt()}.
     */
    @Test
    void testSetAndGetUpdatedAt() {
        LocalDateTime now = LocalDateTime.now();
        profile.setUpdatedAt(now);
        assertEquals(now, profile.getUpdatedAt());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setUserDni(String)} and
     * {@link PersistentLichessProfileEntity#getUserDni()}.
     */
    @Test
    void testSetAndGetUserDni() {
        profile.setUserDni(USER_DNI);
        assertEquals(USER_DNI, profile.getUserDni());
    }

    /**
     * Verifies {@link PersistentLichessProfileEntity#setUsername(String)} and
     * {@link PersistentLichessProfileEntity#getUsername()}.
     */
    @Test
    void testSetAndGetUsername() {
        profile.setUsername(USERNAME);
        assertEquals(USERNAME, profile.getUsername());
    }

    // Test setting fields to null (if applicable)

    /**
     * Verifies that nullable fields on {@link PersistentLichessProfileEntity} can
     * be explicitly set back to {@code null}.
     */
    @Test
    void testSetFieldsToNull() {
        profile.setBlitzGames(null);
        assertNull(profile.getBlitzGames());

        profile.setBulletGames(null);
        assertNull(profile.getBulletGames());

        profile.setClassicalGames(null);
        assertNull(profile.getClassicalGames());

        profile.setRapidGames(null);
        assertNull(profile.getRapidGames());

        profile.setPuzzleGames(null);
        assertNull(profile.getPuzzleGames());

        profile.setUsername(null);
        assertNull(profile.getUsername());

        profile.setUserDni(null);
        assertNull(profile.getUserDni());
    }
}
