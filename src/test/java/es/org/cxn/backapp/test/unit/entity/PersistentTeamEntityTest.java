package es.org.cxn.backapp.test.unit.entity;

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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.org.cxn.backapp.model.persistence.team.PersistentTeamEntity;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;

/**
 * Unit test class for {@link PersistentTeamEntity}.
 *
 * <p>
 * This class contains test cases to verify the correct behavior of
 * {@link PersistentTeamEntity}, including constructor initialization, equality,
 * hash code, and getter/setter methods for team attributes and assigned or
 * preferred {@link PersistentUserEntity} collections.
 * </p>
 *
 * @see PersistentTeamEntity
 * @see PersistentUserEntity
 */
class PersistentTeamEntityTest {

    /**
     * Team entity.
     */
    private PersistentTeamEntity teamEntity;

    /**
     * Default constructor for the test class.
     */
    PersistentTeamEntityTest() {
        // Default constructor
    }

    /**
     * Initializes {@link #teamEntity} with sample team data before each test.
     */
    @BeforeEach
    void setUp() {
        teamEntity = new PersistentTeamEntity("ChessTeam", "Primera", "A club for chess lovers");
    }

    /**
     * Verifies {@code equals} behavior between equal and distinct
     * {@link PersistentTeamEntity} instances.
     */
    @Test
    void shouldCheckEquality() {
        PersistentTeamEntity sameTeam = new PersistentTeamEntity("ChessTeam", "Primera", "A club for chess lovers");
        PersistentTeamEntity differentTeam = new PersistentTeamEntity("OtherTeam", "Segunda", "Different club");

        assertThat(teamEntity).isEqualTo(sameTeam);
        assertThat(teamEntity).isNotEqualTo(differentTeam);
    }

    /**
     * Verifies that equal {@link PersistentTeamEntity} instances produce the same
     * hash code.
     */
    @Test
    void shouldGenerateSameHashCodeForEqualObjects() {
        PersistentTeamEntity sameTeam = new PersistentTeamEntity("ChessTeam", "Primera", "A club for chess lovers");
        assertThat(teamEntity).hasSameHashCodeAs(sameTeam);
    }

    /**
     * Verifies that the parameterized constructor initializes name, category, and
     * description while leaving assigned users empty.
     */
    @Test
    void shouldInitializeWithConstructor() {
        assertThat(teamEntity.getName()).isEqualTo("ChessTeam");
        assertThat(teamEntity.getCategory()).isEqualTo("Primera");
        assertThat(teamEntity.getDescription()).isEqualTo("A club for chess lovers");
        assertThat(teamEntity.getUsersAssigned()).isEmpty();
    }

    /**
     * Verifies setting and getting the team category on
     * {@link PersistentTeamEntity}.
     */
    @Test
    void shouldSetAndGetCategory() {
        teamEntity.setCategory("Segunda");
        assertThat(teamEntity.getCategory()).isEqualTo("Segunda");
    }

    /**
     * Verifies setting and getting the team description on
     * {@link PersistentTeamEntity}.
     */
    @Test
    void shouldSetAndGetDescription() {
        teamEntity.setDescription("Updated description");
        assertThat(teamEntity.getDescription()).isEqualTo("Updated description");
    }

    /**
     * Verifies setting and getting the team name on
     * {@link PersistentTeamEntity}.
     */
    @Test
    void shouldSetAndGetName() {
        teamEntity.setName("NewTeam");
        assertThat(teamEntity.getName()).isEqualTo("NewTeam");
    }

    /**
     * Verifies setting and getting assigned {@link PersistentUserEntity} members on
     * {@link PersistentTeamEntity}.
     */
    @Test
    void shouldSetAndGetUsersAssigned() {
        List<PersistentUserEntity> users = new ArrayList<>();
        users.add(new PersistentUserEntity());
        teamEntity.setUsersAssigned(users);
        assertThat(teamEntity.getUsersAssigned()).hasSize(1);
    }

    /**
     * Verifies setting and getting preferred {@link PersistentUserEntity} members
     * on
     * {@link PersistentTeamEntity}.
     */
    @Test
    void shouldSetAndGetUsersPreferred() {
        List<PersistentUserEntity> users = new ArrayList<>();
        users.add(new PersistentUserEntity());
        teamEntity.setUsersPreferred(users);
        assertThat(teamEntity.getUsersPreferred()).hasSize(1);
    }

}
