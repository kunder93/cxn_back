package es.org.cxn.backapp.model.persistence;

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

import es.org.cxn.backapp.model.ClassSchedulePosterEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class Schedule Poster Entity.
 * <p>
 * Represents the poster for the organization's classes and its associated
 * season.
 * </p>
 *
 * @author Santiago Paz Perez.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity(name = "ClassSchedulePoster")
@Table(name = "class_schedule_poster")
public class PersistentClassSchedulePosterEntity implements ClassSchedulePosterEntity {

    /**
     * Unique identifier of the class schedule poster.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    /**
     * Initial year of the season represented by the poster.
     * For example, 2026 represents the 2026/2027 season.
     */
    @Column(name = "season", nullable = false)
    private Integer season;

    /**
     * Storage path of the poster file.
     */
    @Column(name = "file_path", nullable = false, length = 512)
    private String filePath;

    /**
     * Format of the poster file (PDF or image).
     */
    @Column(name = "file_type", nullable = false, length = 100)
    private String fileType;
}
