package es.org.cxn.backapp.model.persistence;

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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
 * OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL
 * THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS
 * IN THE SOFTWARE.
 * #L%
 */

import java.io.Serial;

import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;

import es.org.cxn.backapp.model.BoardMemberEntity;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * PersistentBoardMemberEntity represents the presentation information of a
 * board member.
 * It maps to the "directivos" table and has a one-to-one relationship with
 * PersistentUserEntity.
 *
 * @author Santiago
 */
@Entity
@Table(name = "directivos")
public class PersistentBoardMemberEntity implements BoardMemberEntity {

    /**
     * The serialization version UID. This is not persisted in the database.
     */
    @Serial
    @Transient
    private static final long serialVersionUID = 1L;

    /**
     * The user's DNI, serving as the primary key and foreign key.
     */
    @Id
    @Column(name = "user_dni", nullable = false, length = 9)
    private String userDni;

    /**
     * The board member's description.
     */
    @Column(name = "description", nullable = false, length = 255)
    private String description;

    /**
     * The path where the board member's image is stored.
     */
    @Column(name = "image_path", length = 150)
    private String imagePath;

    /**
     * The associated user entity.
     */
    @OneToOne
    @JoinColumn(name = "user_dni", referencedColumnName = "dni", insertable = false, updatable = false)
    private PersistentUserEntity user;

    /**
     * Default constructor. This is used by JPA for entity instantiation.
     */
    public PersistentBoardMemberEntity() {
        // Default constructor
    }

    /**
     * Returns the user's DNI.
     *
     * @return the user's DNI.
     */
    @Override
    public String getUserDni() {
        return userDni;
    }

    /**
     * Sets the user's DNI.
     *
     * @param value the user's DNI.
     */
    @Override
    public void setUserDni(final String value) {
        userDni = value;
    }

    /**
     * Returns the board member's description.
     *
     * @return the description.
     */
    @Override
    public String getDescription() {
        return description;
    }

    /**
     * Sets the board member's description.
     *
     * @param value the description.
     */
    @Override
    public void setDescription(final String value) {
        description = value;
    }

    /**
     * Returns the image path.
     *
     * @return the image path.
     */
    @Override
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the image path.
     *
     * @param value the image path.
     */
    @Override
    public void setImagePath(final String value) {
        imagePath = value;
    }

    /**
     * Returns the associated user entity.
     *
     * @return the associated user entity.
     */
    @Override
    @SuppressFBWarnings(value = "EI_EXPOSE_REP", justification = "Returns the associated JPA entity; defensive copy would break entity relationships.")
    public PersistentUserEntity getUser() {
        return user;
    }

    /**
     * Sets the associated user entity.
     *
     * @param value the associated user entity.
     */
    public void setUser(final PersistentUserEntity value) {
        user = value;
        userDni = value == null ? null : value.getDni();
    }
}