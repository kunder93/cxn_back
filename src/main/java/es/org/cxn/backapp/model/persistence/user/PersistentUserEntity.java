package es.org.cxn.backapp.model.persistence.user;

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

import java.io.Serial;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import es.org.cxn.backapp.model.BoardMemberEntity;
import es.org.cxn.backapp.model.FederateState;
import es.org.cxn.backapp.model.UserEntity;
import es.org.cxn.backapp.model.persistence.PersistentAddressEntity;
import es.org.cxn.backapp.model.persistence.PersistentBoardMemberEntity;
import es.org.cxn.backapp.model.persistence.PersistentFederateStateEntity;
import es.org.cxn.backapp.model.persistence.PersistentLichessAuthEntity;
import es.org.cxn.backapp.model.persistence.PersistentOAuthAuthorizationRequestEntity;
import es.org.cxn.backapp.model.persistence.PersistentProfileImageEntity;
import es.org.cxn.backapp.model.persistence.PersistentRoleEntity;
import es.org.cxn.backapp.model.persistence.team.PersistentTeamEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * User Entity.
 * <p>
 * This makes use of JPA annotations for the persistence configuration.
 *
 * @author Santiago Paz Perez.
 */
@Entity(name = "UserEntity")
@Table(name = "users")
@AllArgsConstructor
@Getter
@Setter
public class PersistentUserEntity implements UserEntity {

    /**
     * Serialization ID.
     */
    @Serial
    @Transient
    private static final long serialVersionUID = 1328773388450853291L;

    /**
     * Entity's dni aka Identifier.
     */
    @Id
    @Column(name = "dni", nullable = false, unique = true)
    private String dni;

    /**
     * The user's profile details, including name, surname, birthdate, and gender.
     *
     * <p>
     * This field is marked as {@code @Embedded}, meaning it is part of the
     * {@code PersistentUserEntity} and will be
     * stored in the same table. It is also annotated with {@code @NonNull},
     * ensuring that this field cannot be null.
     * </p>
     */
    @Embedded
    private UserProfile profile;

    /**
     * Password of the user.
     *
     */
    @Column(name = "password", nullable = false, unique = false)
    private String password;

    /**
     * Email of the user.
     *
     */
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    /**
     * Kind of user member.
     *
     */
    @Column(name = "kind_member", nullable = false, unique = false)
    @Enumerated(EnumType.STRING)
    private UserType kindMember = UserType.SOCIO_NUMERO;

    /**
     * Date time when user initiate unsubscribe proccess.
     */
    @Column(name = "unsubscribe_date", nullable = true, unique = false)
    private LocalDateTime unsubscribeDate;

    /**
     * User status boolean, enabled or disiabled, true or false.
     */
    @Column(name = "enabled", nullable = false, unique = false)
    private boolean enabled = Boolean.TRUE;

    /**
     * Roles associated with this user.
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "role_users", joinColumns = @JoinColumn(name = "user_dni"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<PersistentRoleEntity> roles;

    /**
     * The user address.
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private PersistentAddressEntity address;

    /**
     * The user lichess auth for lichess API usage.
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private PersistentLichessAuthEntity lichessAuth;

    /**
     * The user OAuth authorization request for OAuth API usage.
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private PersistentOAuthAuthorizationRequestEntity oauthAuthorizationRequest;

    /**
     * The associated profile image entity. This establishes a one-to-one
     * relationship between the user and their
     * profile image.
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private PersistentProfileImageEntity profileImage;

    /**
     * The associated profile image entity. This establishes a one-to-one
     * relationship between the user and their
     * profile image.
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, optional = false)
    private PersistentFederateStateEntity federateState;

    /**
     * Team where user is assigned.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_team_name", referencedColumnName = "name", nullable = true)
    private PersistentTeamEntity teamAssigned;

    /**
     * Team that user select as preferred.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "preferred_team_name", referencedColumnName = "name", nullable = true)
    private PersistentTeamEntity teamPreferred;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private PersistentBoardMemberEntity boardMember;

    /**
     * No-args constructor. If use remember change values of federateState cause it
     * needs valid user dni.
     */
    public PersistentUserEntity() {
        this.roles = new HashSet<>();
        this.federateState = new PersistentFederateStateEntity(
                "",
                "",
                "",
                false,
                LocalDate.now(),
                FederateState.NO_FEDERATE);
    }

    /**
     * Custom constructor for Lombok's {@code @Builder} to initialize a user entity.
     *
     * <p>
     * This constructor ensures that the {@code federateState} is initialized based
     * on the provided {@code dni}. If the
     * {@code dni} is non-null and non-empty, a new
     * {@link PersistentFederateStateEntity} is created with initial
     * values.
     * </p>
     *
     * @param dni        the user's DNI (identification number). Must not be null or
     *                   empty if {@code federateState} is
     *                   to be initialized.
     * @param profile    the user's profile details including name, surname,
     *                   birthdate, and gender. Must not be null.
     * @param password   the user's password. Must not be null.
     * @param email      the user's email address. Must not be null.
     * @param kindMember the user's membership type. Can be null; defaults to
     *                   {@code UserType.SOCIO_NUMERO}.
     * @param enabled    indicates whether the user account is enabled. Must not be
     *                   null.
     * @param roles      a set of roles associated with the user. Can be null;
     *                   defaults to an empty set.
     */
    @Builder
    public PersistentUserEntity(final String dni, final UserProfile profile, final String password,
            final String email, final UserType kindMember, final Boolean enabled,
            final Set<PersistentRoleEntity> roles) {
        this.dni = dni;
        this.profile = profile != null ? new UserProfile(profile) : null;
        this.password = password;
        this.email = email;
        this.kindMember = kindMember != null ? kindMember : UserType.SOCIO_NUMERO;
        this.enabled = Objects.requireNonNullElse(enabled, Boolean.TRUE);
        this.roles = roles != null ? roles : new HashSet<>();

        // Now dni is already assigned, initialize federateState
        if (dni != null && !dni.isEmpty()) {
            this.federateState = new PersistentFederateStateEntity(
                    this.dni,
                    "", // Initial value for dniFrontImageUrl
                    "", // Initial value for dniBackImageUrl
                    false, // Initial value for automaticRenewal
                    LocalDate.now(), // Set dniLastUpdate to current date
                    FederateState.NO_FEDERATE);
        }
    }

    /**
     * Add new role.
     */
    @Override
    public boolean addRole(final PersistentRoleEntity role) {
        final var result = this.roles.add(role);
        role.getUsers().add(this);
        return result;
    }

    /**
     * Equals with dni and email field.
     */
    @Override
    public boolean equals(final Object obj) {
        final boolean isEqual;

        if (this == obj) {
            isEqual = true;
        } else if (obj == null || this.getClass() != obj.getClass()) {
            isEqual = false;
        } else {
            final var other = (PersistentUserEntity) obj;
            isEqual = Objects.equals(dni, other.dni) && Objects.equals(email, other.email);
        }

        return isEqual;
    }

    /**
     * Generate complete name with user name, first name and second surname.
     *
     * @return The complete user name, name, first surname and second surname.
     */
    @Override
    public String getCompleteName() {
        return profile.getName() + " " + profile.getFirstSurname() + " " + profile.getSecondSurname();
    }

    /**
     * Hash code with dni and email fields.
     */
    @Override
    public int hashCode() {
        return Objects.hash(dni, email);
    }

    /**
     * Remove role.
     */
    @Override
    public boolean removeRole(final PersistentRoleEntity role) {
        final var result = this.roles.remove(role);
        role.getUsers().remove(this);
        return result;
    }

    /**
     * Sets the initial federate state for the current entity based on the provided
     * DNI.
     */
    public void setInitialFederateState() {
        if (this.dni != null && !this.dni.isEmpty()) {
            this.federateState = new PersistentFederateStateEntity(
                    this.dni,
                    "", // Initial value for dniFrontImageUrl
                    "", // Initial value for dniBackImageUrl
                    false, // Initial value for automaticRenewal
                    LocalDate.now(), // Set dniLastUpdate to current date
                    FederateState.NO_FEDERATE);
        }
    }

    /**
     * Sets the associated board member entity and synchronizes the relationship.
     *
     * @param value the board member entity.
     */
    @Override
    public void setBoardMember(final BoardMemberEntity value) {
        if (value != null && !(value instanceof PersistentBoardMemberEntity)) {
            throw new IllegalArgumentException("Unsupported board member entity implementation.");
        }

        this.boardMember = (PersistentBoardMemberEntity) value;

        if (this.boardMember != null) {
            this.boardMember.setUser(this);
        }
    }
}
