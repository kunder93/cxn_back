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

/**
 * Interface representing the class schedule poster of the organization.
 * This interface provides access to the poster's associated season,
 * storage path and file format.
 *
 * @author Santiago Paz.
 */
public interface ClassSchedulePosterEntity extends Serializable {

    /**
     * Gets the unique identifier of the class schedule poster.
     *
     * @return The poster identifier.
     */
    Long getId();

    /**
     * Gets the initial year of the season represented by the poster.
     *
     * @return The initial year of the season. For example, 2026 represents
     *         2026/2027.
     */
    Integer getSeason();

    /**
     * Gets the storage path of the poster file.
     *
     * @return The poster file location.
     */
    String getFilePath();

    /**
     * Gets the format of the poster file.
     *
     * @return The poster file format (PDF or image).
     */
    String getFileType();
}
