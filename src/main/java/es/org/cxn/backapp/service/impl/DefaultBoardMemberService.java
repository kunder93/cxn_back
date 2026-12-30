package es.org.cxn.backapp.service.impl;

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

import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import es.org.cxn.backapp.model.BoardMemberEntity;
import es.org.cxn.backapp.model.UserRoleName;
import es.org.cxn.backapp.repository.BoardMemberEntityRepository;
import es.org.cxn.backapp.service.BoardMemberService;
import es.org.cxn.backapp.service.ImageStorageService;
import es.org.cxn.backapp.service.exceptions.BoardMemberServiceException;
import es.org.cxn.backapp.service.impl.storage.FileLocation;

/**
 * Default implementation of {@link BoardMemberService}.
 *
 * @author Santiago
 */
@Service
public final class DefaultBoardMemberService implements BoardMemberService {

    private static final String ERROR_RETRIEVING_BOARD_MEMBERS = "An error occurred while retrieving board members.";

    private static final String ERROR_BOARD_MEMBER_NOT_FOUND = "Board member not found.";

    private static final String ERROR_BOARD_MEMBER_IMAGE_NOT_FOUND = "Board member image not found.";

    private static final String ERROR_RETRIEVING_BOARD_MEMBER_IMAGE = "An error occurred while retrieving the board member image.";

    private static final String ERROR_UPDATING_BOARD_MEMBER = "An error occurred while updating the board member.";

    private final BoardMemberEntityRepository boardMemberEntityRepository;

    private final ImageStorageService imageStorageService;

    /**
     * Constructs the service with its required dependencies.
     *
     * @param boardMemberEntityRepository repository for board members.
     * @param imageStorageService         service for image storage operations.
     */
    public DefaultBoardMemberService(
            final BoardMemberEntityRepository boardMemberEntityRepository,
            final ImageStorageService imageStorageService) {
        this.boardMemberEntityRepository = boardMemberEntityRepository;
        this.imageStorageService = imageStorageService;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Map<UserRoleName, List<BoardMemberEntity>> getAllGroupedByRole()
            throws BoardMemberServiceException {

        final Map<UserRoleName, List<BoardMemberEntity>> membersByRole = new EnumMap<>(UserRoleName.class);

        membersByRole.put(UserRoleName.ROLE_PRESIDENTE, new ArrayList<>());
        membersByRole.put(UserRoleName.ROLE_SECRETARIO, new ArrayList<>());
        membersByRole.put(UserRoleName.ROLE_TESORERO, new ArrayList<>());
        membersByRole.put(UserRoleName.ROLE_VOCAL, new ArrayList<>());

        try {
            for (final BoardMemberEntity boardMember : boardMemberEntityRepository.findAll()) {
                classifyBoardMember(boardMember, membersByRole);
            }

            membersByRole.replaceAll((role, members) -> List.copyOf(members));

            return Map.copyOf(membersByRole);

        } catch (final RuntimeException exception) {
            throw new BoardMemberServiceException(
                    ERROR_RETRIEVING_BOARD_MEMBERS, exception);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public byte[] getImageByPath(final String imagePath) throws BoardMemberServiceException {

        if (imagePath == null || imagePath.isBlank()) {
            throw new BoardMemberServiceException(
                    ERROR_BOARD_MEMBER_IMAGE_NOT_FOUND);
        }

        try {
            return imageStorageService.loadImage(imagePath);

        } catch (final IOException | RuntimeException exception) {
            throw new BoardMemberServiceException(
                    ERROR_RETRIEVING_BOARD_MEMBER_IMAGE, exception);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void update(
            final String dni,
            final String description,
            final MultipartFile image) throws BoardMemberServiceException {

        final var boardMember = boardMemberEntityRepository.findById(dni)
                .orElseThrow(() -> new BoardMemberServiceException(
                        ERROR_BOARD_MEMBER_NOT_FOUND));

        if (description == null && (image == null || image.isEmpty())) {
            return;
        }

        String newImagePath = null;
        final String oldImagePath = boardMember.getImagePath();

        try {
            if (image != null && !image.isEmpty()) {
                newImagePath = imageStorageService.saveImage(
                        image,
                        FileLocation.BOARD_MEMBER_IMAGES,
                        dni);
            }

            if (description != null) {
                boardMember.setDescription(description);
            }

            if (newImagePath != null) {
                boardMember.setImagePath(newImagePath);
            }

            boardMemberEntityRepository.save(boardMember);

        } catch (final IOException | RuntimeException exception) {
            throw new BoardMemberServiceException(
                    ERROR_UPDATING_BOARD_MEMBER, exception);
        }

        if (newImagePath != null
                && oldImagePath != null
                && !oldImagePath.isBlank()) {
            try {
                imageStorageService.deleteImage(oldImagePath);
            } catch (final IOException exception) {
                throw new BoardMemberServiceException(
                        ERROR_UPDATING_BOARD_MEMBER, exception);
            }
        }
    }

    /**
     * Classifies a board member according to the directorial roles assigned
     * to their associated user.
     *
     * @param boardMember   the board member to classify.
     * @param membersByRole the map where the member will be classified.
     */
    private void classifyBoardMember(
            final BoardMemberEntity boardMember,
            final Map<UserRoleName, List<BoardMemberEntity>> membersByRole) {

        for (final var role : boardMember.getUser().getRoles()) {
            final List<BoardMemberEntity> members = membersByRole.get(role.getName());

            if (members != null) {
                members.add(boardMember);
            }
        }
    }
}
