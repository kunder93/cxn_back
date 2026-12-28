package es.org.cxn.backapp.service.impl;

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
import java.time.LocalDate;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import es.org.cxn.backapp.model.ClassSchedulePosterEntity;
import es.org.cxn.backapp.model.persistence.PersistentClassSchedulePosterEntity;
import es.org.cxn.backapp.repository.ClassSchedulePosterEntityRepository;
import es.org.cxn.backapp.service.ClassService;
import es.org.cxn.backapp.service.ImageStorageService;
import es.org.cxn.backapp.service.exceptions.ClassServiceException;
import es.org.cxn.backapp.service.impl.storage.FileLocation;
import jakarta.transaction.Transactional;

/**
 * Default implementation of the {@link ClassService}.
 *
 * @author Santiago Paz.
 */
@Service
public class DefaultClassService implements ClassService {

    /**
     * Repository for the class schedule poster entity.
     */
    private final ClassSchedulePosterEntityRepository posterRepository;

    /**
     * Service for storing and retrieving poster files.
     */
    private final ImageStorageService imageStorageService;

    /**
     * Constructs the class service with its required dependencies.
     *
     * @param repository     the class schedule poster repository.
     * @param storageService the file storage service.
     */
    public DefaultClassService(final ClassSchedulePosterEntityRepository repository,
            final ImageStorageService storageService) {
        super();
        posterRepository = repository;
        imageStorageService = storageService;
    }

    /**
     * Saves or replaces the organization's class schedule poster.
     *
     * @param season the initial year of the season represented by the poster.
     * @param poster the PDF or image file to store.
     * @return the saved class schedule poster.
     * @throws ClassServiceException if the poster cannot be saved.
     */
    @Transactional
    @Override
    public ClassSchedulePosterEntity save(final Integer season, final MultipartFile poster)
            throws ClassServiceException {
        validateSeason(season);
        validateFile(poster);

        final var existingPoster = posterRepository.findAll().stream().findFirst().orElse(null);
        final String previousFilePath = existingPoster == null ? null : existingPoster.getFilePath();

        try {
            final String filePath = imageStorageService.saveImage(poster, FileLocation.CLASS_SCHEDULE_POSTERS);
            final String fileType = poster.getContentType();
            final var posterEntity = existingPoster == null
                    ? new PersistentClassSchedulePosterEntity()
                    : existingPoster;

            posterEntity.setSeason(season);
            posterEntity.setFilePath(filePath);
            posterEntity.setFileType(fileType);

            final var savedPoster = posterRepository.save(posterEntity);

            if (previousFilePath != null && !previousFilePath.equals(filePath)) {
                imageStorageService.deleteImage(previousFilePath);
            }

            return savedPoster;
        } catch (IOException | DataIntegrityViolationException ex) {
            throw new ClassServiceException("Class schedule poster cannot be saved", ex);
        }
    }

    /**
     * Retrieves the current class schedule poster.
     *
     * @return the current poster.
     * @throws ClassServiceException if no poster exists.
     */
    @Override
    public ClassSchedulePosterEntity find() throws ClassServiceException {
        return posterRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ClassServiceException("Class schedule poster not found"));
    }

    /**
     * Retrieves the content of the current class schedule poster.
     *
     * @return the poster file content.
     * @throws ClassServiceException if the poster cannot be loaded.
     */
    @Override
    public byte[] findFile() throws ClassServiceException {
        final var poster = find();

        try {
            return imageStorageService.loadImage(poster.getFilePath());
        } catch (IOException ex) {
            throw new ClassServiceException("Class schedule poster file cannot be loaded", ex);
        }
    }

    /**
     * Removes the current class schedule poster.
     *
     * @throws ClassServiceException if the poster cannot be found or removed.
     */
    @Transactional
    @Override
    public void remove() throws ClassServiceException {
        final var poster = find();

        try {
            imageStorageService.deleteImage(poster.getFilePath());
            posterRepository.deleteById(poster.getId());
        } catch (IOException | IllegalArgumentException ex) {
            throw new ClassServiceException("Class schedule poster cannot be removed", ex);
        }
    }

    /**
     * Validates the season against the permitted range.
     *
     * @param season the initial year of the season.
     * @throws ClassServiceException if the season is outside the permitted range.
     */
    private void validateSeason(final Integer season) throws ClassServiceException {
        if (season == null) {
            throw new ClassServiceException("Season cannot be null");
        }

        final int currentYear = LocalDate.now().getYear();

        if (season < currentYear - 1 || season > currentYear) {
            throw new ClassServiceException("Season must be the current year or the previous year");
        }
    }

    /**
     * Validates the uploaded poster file.
     *
     * @param poster the file to validate.
     * @throws ClassServiceException if the file is empty or has an unsupported
     *                               format.
     */
    private void validateFile(final MultipartFile poster) throws ClassServiceException {
        if (poster == null || poster.isEmpty()) {
            throw new ClassServiceException("Class schedule poster file cannot be empty");
        }

        final String contentType = poster.getContentType();

        if (contentType == null
                || (!contentType.equals("application/pdf") && !contentType.startsWith("image/"))) {
            throw new ClassServiceException("Only PDF and image files are supported");
        }
    }
}