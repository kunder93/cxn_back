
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

import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import es.org.cxn.backapp.service.TeamService;
import es.org.cxn.backapp.service.dto.UserTeamInfoDto;
import es.org.cxn.backapp.service.exceptions.TeamServiceException;

/**
 * Controller class for managing team-related operations such as creation, retrieval, modification, and deletion of
 * teams and their members.
 */
@RestController
@RequestMapping("/api/team/preference")
public class TeamPreferenceController {

    /**
     * Max length of team name.
     */
    private static final int TEAM_NAME_MAX_LENGTH = 100;

    /**
     * The team service.
     */
    private final TeamService teamService;

    /**
     * Constructor for TeamPreferenceController.
     *
     * @param service The TeamService instance for handling team operations.
     */
    public TeamPreferenceController(final TeamService service) {
        super();
        teamService = service;
    }

    /**
     * Returns the email of the authenticated user.
     *
     * @return the authenticated user's email.
     * @throws ResponseStatusException if the user is not authenticated.
     */
    private String getAuthenticatedUserEmail() {
        final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }

        return authentication.getName();
    }

    /**
     * Adds the specified team as the user's preferred team, or removes it if it is already set as preferred.
     *
     * @param teamName the name of the team to add or remove as a preferred team.
     * @return the updated user team information.
     */
    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/{teamName}")
    public ResponseEntity<UserTeamInfoDto> addOrRemoveUserToTeam(
            @PathVariable @Size(max = TEAM_NAME_MAX_LENGTH) final String teamName) {
        final var userEmail = getAuthenticatedUserEmail();
        try {
            final var userInfo = teamService.addOrRemoveTeamPreference(userEmail, teamName);
            return ResponseEntity.ok(userInfo);
        } catch (TeamServiceException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

    /**
     * Deletes user own team preference.
     *
     * @return Ok response (HTTP 200) if successful.
     */
    @PreAuthorize("isAuthenticated()")
    @DeleteMapping()
    public ResponseEntity<UserTeamInfoDto> removeTeam() {
        final var userEmail = getAuthenticatedUserEmail();
        try {
            final var userInfo = teamService.removeTeamPreference(userEmail);
            return ResponseEntity.ok(userInfo);
        } catch (TeamServiceException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage(), ex);
        }
    }

}
