package es.org.cxn.backapp.model;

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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
 * OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL
 * THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
 * FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS
 * IN THE SOFTWARE.
 * #L%
 */

/**
 * Represents a board member entity within the application. This interface
 * defines methods to get and set the presentation information associated
 * with a board member, including their DNI, description, image path, and user.
 */
public interface BoardMemberEntity extends java.io.Serializable {

    /**
     * Retrieves the DNI of the user associated with this board member.
     *
     * @return the user's DNI.
     */
    String getUserDni();

    /**
     * Sets the user's DNI.
     *
     * @param value the user's DNI.
     */
    void setUserDni(String value);

    /**
     * Retrieves the board member's description.
     *
     * @return the description of the board member.
     */
    String getDescription();

    /**
     * Sets the board member's description.
     *
     * @param value the description to set.
     */
    void setDescription(String value);

    /**
     * Retrieves the path where the board member's image is stored.
     *
     * @return the image path.
     */
    String getImagePath();

    /**
     * Sets the image path.
     *
     * @param value the image path to set.
     */
    void setImagePath(String value);

    /**
     * Retrieves the user associated with this board member.
     *
     * @return the {@link UserEntity} associated with this board member.
     */
    UserEntity getUser();
}