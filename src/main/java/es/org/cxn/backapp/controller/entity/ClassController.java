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

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import es.org.cxn.backapp.model.ClassSchedulePosterEntity;
import es.org.cxn.backapp.model.form.responses.ClassSchedulePosterResponse;
import es.org.cxn.backapp.service.ClassService;
import es.org.cxn.backapp.service.exceptions.ClassServiceException;

/**
 * REST controller for class schedule poster management.
 *
 * @author Santiago Paz.
 */
@RestController
@RequestMapping("/api/classes")
public class ClassController {

    /**
     * The class service.
     */
    private final ClassService classService;

    /**
     * Constructs a controller with the specified dependencies.
     *
     * @param service the class service.
     */
    public ClassController(final ClassService service) {
        classService = service;
    }

    @GetMapping(path = "/poster")
    public ResponseEntity<ClassSchedulePosterResponse> getPoster() throws ClassServiceException {
        final ClassSchedulePosterEntity poster = classService.find();

        final ClassSchedulePosterResponse response = new ClassSchedulePosterResponse(
                poster.getSeason(),
                poster.getFileType());

        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the current class schedule poster file.
     *
     * @return the poster file content.
     * @throws ClassServiceException if the poster cannot be loaded.
     */
    @GetMapping(path = "/poster/file")
    public ResponseEntity<byte[]> getPosterFile() throws ClassServiceException {
        final ClassSchedulePosterEntity poster = classService.find();
        final byte[] file = classService.findFile();

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(poster.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(file);
    }

    /**
     * Creates or replaces the class schedule poster.
     *
     * @param season the initial year of the season.
     * @param poster the PDF or image file.
     * @return the saved poster metadata.
     * @throws ClassServiceException if the poster cannot be saved.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'PRESIDENTE', 'TESORERO')")
    @PutMapping(path = "/poster", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ClassSchedulePosterResponse> savePoster(
            @RequestParam("season") final Integer season,
            @RequestParam("poster") final MultipartFile poster) throws ClassServiceException {

        final ClassSchedulePosterEntity saved = classService.save(season, poster);

        return ResponseEntity.ok(new ClassSchedulePosterResponse(
                saved.getSeason(),
                saved.getFileType()));
    }

    /**
     * Removes the current class schedule poster.
     *
     * @return HTTP status 204 when the poster has been removed.
     * @throws ClassServiceException if the poster cannot be removed.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'PRESIDENTE', 'TESORERO')")
    @DeleteMapping(path = "/poster")
    public ResponseEntity<Void> removePoster() throws ClassServiceException {
        classService.remove();
        return ResponseEntity.noContent().build();
    }
}