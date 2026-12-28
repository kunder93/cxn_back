package es.org.cxn.backapp.service;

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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 * #L%
 */

import org.springframework.web.multipart.MultipartFile;

import es.org.cxn.backapp.model.ClassSchedulePosterEntity;
import es.org.cxn.backapp.service.exceptions.ClassServiceException;

/**
 * Interface for the service that handles class schedule poster operations.
 *
 * @author Santiago Paz.
 */
public interface ClassService {

    /**
     * Saves or replaces the class schedule poster for the organization.
     *
     * @param season The initial year of the season represented by the poster.
     * @param poster The PDF or image file to be stored.
     * @return The newly saved {@link ClassSchedulePosterEntity}.
     * @throws ClassServiceException If the poster cannot be saved.
     */
    ClassSchedulePosterEntity save(Integer season, MultipartFile poster) throws ClassServiceException;

    /**
     * Retrieves the current class schedule poster.
     *
     * @return The current {@link ClassSchedulePosterEntity}.
     * @throws ClassServiceException If the poster cannot be found.
     */
    ClassSchedulePosterEntity find() throws ClassServiceException;

    /**
     * Retrieves the content of the current class schedule poster.
     *
     * @return The poster file content.
     * @throws ClassServiceException If the poster cannot be loaded.
     */
    byte[] findFile() throws ClassServiceException;

    /**
     * Removes the current class schedule poster.
     *
     * @throws ClassServiceException If the poster cannot be found or removed.
     */
    void remove() throws ClassServiceException;
}