package es.org.cxn.backapp.model;

/*-
 * #%L
 * CXN-back-app
 * %%
 * Copyright (C) 2022 - 2026 Círculo Xadrez Narón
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

import java.io.Serializable;
import java.util.Set;

import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;

/**
 * A simple entity to be used as an example.
 *
 * @author Santiago Paz Perez
 */
public interface RoleEntity extends Serializable {

    /**
     * Returns the identifier assigned to this entity.
     *
     * @return the entity's identifier
     */
    Integer getIdentifier();

    /**
     * Returns the name of role.
     *
     * @return the role name
     */
    UserRoleName getName();

    /**
     * Returns the users associated to this role.
     *
     * @return the user set
     */
    Set<PersistentUserEntity> getUsers();

    /**
     * Indicates whether this role represents a board position.
     *
     * @return {@code true} if this role represents a board position
     */
    boolean isBoardPosition();

    /**
     * Returns the minimum number of users that must have this role.
     *
     * @return the minimum number of members
     */
    int getMinMembers();

    /**
     * Returns the maximum number of users that can have this role.
     *
     * @return the maximum number of members, or {@code null} if unlimited
     */
    Integer getMaxMembers();

    /**
     * Sets the identifier assigned to this role.
     *
     * @param identifier the identifier for the role
     */
    void setIdentifier(Integer identifier);

    /**
     * Changes the name of the role.
     *
     * @param roleName the name to set on role
     */
    void setName(UserRoleName roleName);

    /**
     * Changes the users associated to this role.
     *
     * @param users Set of users have relation
     */
    void setUsers(Set<PersistentUserEntity> users);

    /**
     * Sets whether this role represents a board position.
     *
     * @param boardPosition whether this role is a board position
     */
    void setBoardPosition(boolean boardPosition);

    /**
     * Sets the minimum number of users that must have this role.
     *
     * @param minMembers the minimum number of members
     */
    void setMinMembers(int minMembers);

    /**
     * Sets the maximum number of users that can have this role.
     *
     * @param maxMembers the maximum number of members, or {@code null} if unlimited
     */
    void setMaxMembers(Integer maxMembers);
}
