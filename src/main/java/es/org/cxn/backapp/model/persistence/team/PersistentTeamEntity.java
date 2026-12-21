
package es.org.cxn.backapp.model.persistence.team;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import es.org.cxn.backapp.model.TeamEntity;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;

/**
 * PersistentTeamEntity is a JPA entity that represents a team in the application.
 *
 * <p>
 * This entity implements the {@link TeamEntity} interface and maps to the "team" table in the database. Each team is
 * uniquely identified by its name, and it contains a category, a description, and a list of users that belong to the
 * team.
 * </p>
 *
 * @author Santiago
 */
@Entity(name = "Team")
@Table(name = "team")
public class PersistentTeamEntity implements TeamEntity {

    /**
     * The name max length allowed.
     */
    private static final int NAME_LENGTH = 100;

    /**
     * The category max length allowed.
     */
    private static final int CATEGORY_LENGTH = 100;

    /**
     * The description max length allowed.
     */
    private static final int DESCRIPTION_LENGTH = 100;

    /**
     * Generated UID for serialization.
     */
    private static final long serialVersionUID = -2334928772024222275L;

    /**
     * The unique name of the team. This is the primary key.
     */
    @Id
    @Column(name = "name", length = NAME_LENGTH, nullable = false)
    private String name;

    /**
     * The category of the team.
     */
    @Column(name = "category", length = CATEGORY_LENGTH, nullable = false)
    private String category;

    /**
     * The description of the team.
     */
    @Column(name = "description", length = DESCRIPTION_LENGTH, nullable = false)
    private String description;

    /**
     * The list of users that are assigned to this team.
     */
    @OneToMany(mappedBy = "teamAssigned")
    private List<PersistentUserEntity> usersAssigned = new ArrayList<>();

    /**
     * The list of users that have this team as or.
     */
    @OneToMany(mappedBy = "teamPreferred")
    private List<PersistentUserEntity> usersPreferred = new ArrayList<>();

    /**
     * Default constructor.
     */
    public PersistentTeamEntity() {
        // For JPA
    }

    /**
     * Constructs a PersistentTeamEntity with the specified name, category, and description.
     *
     * @param name        the unique name of the team.
     * @param category    the category of the team.
     * @param description the description of the team.
     */
    public PersistentTeamEntity(final String name, final String category, final String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    /**
     * Redefines equality based on {@code name}, {@code category}, and {@code description}.
     *
     * @param obj the object to compare with.
     * @return true if the given object is equal to this team, false otherwise.
     */
    @Override
    public boolean equals(final Object obj) {
        boolean equals = this == obj;

        if (!equals && obj instanceof PersistentTeamEntity) {
            final PersistentTeamEntity that = (PersistentTeamEntity) obj;

            equals = Objects.equals(name, that.name)
                    && Objects.equals(category, that.category)
                    && Objects.equals(description, that.description);
        }

        return equals;
    }

    /**
     * Gets the category of the team.
     *
     * @return the team's category.
     */
    @Override
    public String getCategory() {
        return category;
    }

    /**
     * Gets the description of the team.
     *
     * @return the team's description.
     */
    @Override
    public String getDescription() {
        return description;
    }

    /**
     * Gets the name of the team.
     *
     * @return the team's name.
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Gets a defensive copy of the users assigned to the team.
     *
     * @return a copy of the list of assigned users.
     */
    @Override
    public List<PersistentUserEntity> getUsersAssigned() {
        return new ArrayList<>(usersAssigned);
    }

    /**
     * Gets a defensive copy of the users that have this team as preferred.
     *
     * @return a copy of the list of preferred users.
     */
    @Override
    public List<PersistentUserEntity> getUsersPreferred() {
        return new ArrayList<>(usersPreferred);
    }

    /**
     * Generates the hash code using {@code name}, {@code category}, and {@code description}.
     *
     * @return the hash code.
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, category, description);
    }

    /**
     * Sets the category of the team.
     *
     * @param val the category to set.
     */
    @Override
    public void setCategory(final String val) {
        category = val;
    }

    /**
     * Sets the description of the team.
     *
     * @param val the description to set.
     */
    @Override
    public void setDescription(final String val) {
        description = val;
    }

    /**
     * Sets the name of the team.
     *
     * @param val the name to set.
     */
    @Override
    public void setName(final String val) {
        name = val;
    }

    /**
     * Sets the users assigned to the team using a defensive copy.
     *
     * @param val list of users to associate with the team.
     */
    @Override
    public void setUsersAssigned(final List<PersistentUserEntity> val) {
        usersAssigned = val != null ? new ArrayList<>(val) : new ArrayList<>();
    }

    /**
     * Sets the users that have this team as preferred using a defensive copy.
     *
     * @param val list of users to associate with the team.
     */
    @Override
    public void setUsersPreferred(final List<PersistentUserEntity> val) {
        usersPreferred = val != null ? new ArrayList<>(val) : new ArrayList<>();
    }
}
