package es.org.cxn.backapp.service;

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
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
 * OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 * #L%
 */

import java.util.List;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import es.org.cxn.backapp.model.BoardMemberEntity;
import es.org.cxn.backapp.model.UserRoleName;
import es.org.cxn.backapp.service.exceptions.BoardMemberServiceException;

/**
 * Service interface for managing board member information.
 *
 * @author Santiago
 */
public interface BoardMemberService {

        /**
         * Retrieves all board members grouped by their directorial role.
         *
         * @return a map containing board members grouped by role.
         * @throws BoardMemberServiceException if an error occurs while retrieving
         *                                     board members.
         */
        Map<UserRoleName, List<BoardMemberEntity>> getAllGroupedByRole()
                        throws BoardMemberServiceException;

        /**
         * Retrieves an image using its stored path.
         *
         * @param imagePath the stored image path.
         * @return the image content.
         * @throws BoardMemberServiceException if the image cannot be retrieved.
         */
        byte[] getImageByPath(String imagePath) throws BoardMemberServiceException;

        /**
         * Updates the description and/or image associated with a board member.
         *
         * <p>
         * Both parameters are optional. A null description or an empty image
         * leaves the corresponding existing value unchanged.
         * </p>
         *
         * @param dni         the DNI identifying the board member.
         * @param description the new description, or null to preserve the existing one.
         * @param image       the new image, or null/empty to preserve the existing one.
         * @throws BoardMemberServiceException if the board member cannot be found
         *                                     or the update fails.
         */
        void update(String dni, String description, MultipartFile image)
                        throws BoardMemberServiceException;
}