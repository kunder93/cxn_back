
package es.org.cxn.backapp.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;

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

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import es.org.cxn.backapp.model.persistence.user.PersistentOneTimeTokenEntity;

/**
 * Repository interface for managing {@link PersistentOneTimeTokenEntity} entities. Extends JpaRepository to provide
 * standard CRUD operations.
 */
public interface OneTimeTokenEntityRepository extends JpaRepository<PersistentOneTimeTokenEntity, String> {
    /**
     * Deletes all one-time token entities that have expired before the specified instant.
     *
     * @param now the {@link java.time.Instant} before which tokens are considered expired and should be deleted.
     */
    void deleteByExpiredAtBefore(java.time.Instant now);

    /**
     * Finds and locks a one-time token entity by its token value.
     *
     * @param tokenValue the token value to search for.
     * @return an {@link Optional} containing the found {@link PersistentOneTimeTokenEntity}, or empty if none found.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PersistentOneTimeTokenEntity> findByTokenValue(String tokenValue);
}
