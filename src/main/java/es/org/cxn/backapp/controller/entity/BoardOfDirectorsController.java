
package es.org.cxn.backapp.controller.entity;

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

import java.util.List;
import java.util.Map;

import org.apache.tika.Tika;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import es.org.cxn.backapp.model.BoardMemberEntity;
import es.org.cxn.backapp.model.UserRoleName;
import es.org.cxn.backapp.model.form.responses.directors.BoardMemberResponse;
import es.org.cxn.backapp.model.form.responses.directors.BoardOfDirectorsResponse;
import es.org.cxn.backapp.service.BoardMemberService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.exceptions.BoardMemberServiceException;
import es.org.cxn.backapp.service.exceptions.UserServiceException;

/**
 * REST controller for retrieving board of directors information and images.
 *
 * @author Santiago Paz.
 */
@RestController
@RequestMapping("/api/boardOfDirectors")
public class BoardOfDirectorsController {

    private static final String ERROR_RETRIEVING_BOARD_OF_DIRECTORS = "An error occurred while retrieving board of directors information.";

    private static final String ERROR_RETRIEVING_BOARD_MEMBER_IMAGE = "An error occurred while retrieving the board member image.";

    private static final Tika TIKA = new Tika();

    private final BoardMemberService boardMemberService;

    /**
     * The user service.
     */
    private final UserService userService;

    /**
     * Constructs the controller with its required dependencies.
     *
     * @param boardMemberService service for board member operations.
     */
    public BoardOfDirectorsController(final BoardMemberService boardMemberService, final UserService userServ) {
        this.boardMemberService = boardMemberService;
        this.userService = userServ;
    }

    /**
     * Retrieves the board of directors information.
     *
     * @return the board of directors information.
     */
    @GetMapping
    public ResponseEntity<BoardOfDirectorsResponse> getBoardOfDirectors() {

        try {
            final Map<UserRoleName, List<BoardMemberEntity>> membersByRole = boardMemberService.getAllGroupedByRole();

            final BoardOfDirectorsResponse response = new BoardOfDirectorsResponse(
                    getFirstMember(membersByRole, UserRoleName.ROLE_PRESIDENTE),
                    getFirstMember(membersByRole, UserRoleName.ROLE_SECRETARIO),
                    getFirstMember(membersByRole, UserRoleName.ROLE_TESORERO),
                    getMembers(membersByRole, UserRoleName.ROLE_VOCAL));

            return ResponseEntity.ok(response);

        } catch (final BoardMemberServiceException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ERROR_RETRIEVING_BOARD_OF_DIRECTORS,
                    exception);
        }
    }

    /**
     * Retrieves a board member image.
     *
     * @param imagePath the stored image path.
     * @return the member image.
     */
    @GetMapping("/image")
    public ResponseEntity<byte[]> getBoardMemberImage(
            @RequestParam final String imagePath) {

        try {
            final byte[] image = boardMemberService.getImageByPath(imagePath);
            final String contentType = TIKA.detect(image);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(image);

        } catch (final BoardMemberServiceException exception) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    exception.getMessage(),
                    exception);

        } catch (final IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ERROR_RETRIEVING_BOARD_MEMBER_IMAGE,
                    exception);
        }
    }

    /**
     * Updates the description and image of the authenticated board member.
     *
     * @param description the new description, or {@code null} to keep the current
     *                    one.
     * @param image       the new image, or {@code null} to keep the current one.
     * @return no content when the update is successful.
     */
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('PRESIDENTE', 'SECRETARIO', 'TESORERO', 'VOCAL')")
    public ResponseEntity<Void> updateOwnBoardMember(
            @RequestParam(required = false) final String description,
            @RequestParam(required = false) final MultipartFile image) {

        // Obtain the authenticated user's email from the security context.
        final String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        try {
            final var user = userService.findByEmail(email);

            boardMemberService.update(user.getDni(), description, image);

            return ResponseEntity.noContent().build();

        } catch (final UserServiceException | BoardMemberServiceException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    exception.getMessage(),
                    exception);
        }
    }

    /**
     * Updates the description and image of a board member.
     * Only administrators can perform this operation.
     *
     * @param dni         the DNI of the board member.
     * @param description the new description, or {@code null} to keep the current
     *                    one.
     * @param image       the new image, or {@code null} to keep the current one.
     * @return no content when the update is successful.
     */
    @PutMapping(value = "/{dni}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN') or hasRole('PRESIDENTE')")
    public ResponseEntity<Void> updateBoardMember(
            @PathVariable final String dni,
            @RequestParam(required = false) final String description,
            @RequestParam(required = false) final MultipartFile image) {

        try {
            boardMemberService.update(dni, description, image);
            return ResponseEntity.noContent().build();

        } catch (final BoardMemberServiceException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    exception.getMessage(),
                    exception);
        }
    }

    /**
     * Retrieves the first member assigned to the specified role.
     *
     * @param membersByRole the members grouped by role.
     * @param role          the role to retrieve.
     * @return the first member, or {@code null} if the role has no members.
     */
    private BoardMemberResponse getFirstMember(
            final Map<UserRoleName, List<BoardMemberEntity>> membersByRole,
            final UserRoleName role) {

        return membersByRole.getOrDefault(role, List.of())
                .stream()
                .findFirst()
                .map(this::toResponse)
                .orElse(null);
    }

    /**
     * Retrieves all members assigned to the specified role.
     *
     * @param membersByRole the members grouped by role.
     * @param role          the role to retrieve.
     * @return the list of members assigned to the role.
     */
    private List<BoardMemberResponse> getMembers(
            final Map<UserRoleName, List<BoardMemberEntity>> membersByRole,
            final UserRoleName role) {

        return membersByRole.getOrDefault(role, List.of())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Converts a board member entity into its response DTO.
     *
     * @param boardMember the board member entity.
     * @return the corresponding response DTO.
     */
    private BoardMemberResponse toResponse(final BoardMemberEntity boardMember) {

        final String image = boardMember.getImagePath() == null
                || boardMember.getImagePath().isBlank()
                        ? null
                        : ServletUriComponentsBuilder.fromCurrentContextPath()
                                .path("/api/boardOfDirectors/image")
                                .queryParam("imagePath", boardMember.getImagePath())
                                .toUriString();

        return new BoardMemberResponse(
                boardMember.getUser().getCompleteName(),
                boardMember.getDescription(),
                image);
    }
}
