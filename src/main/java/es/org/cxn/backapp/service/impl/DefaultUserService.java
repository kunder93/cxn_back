
package es.org.cxn.backapp.service.impl;

import static es.org.cxn.backapp.util.LogUtils.sanitizeForLog;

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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import es.org.cxn.backapp.model.FederateState;
import es.org.cxn.backapp.model.UserEntity;
import es.org.cxn.backapp.model.UserRoleName;
import es.org.cxn.backapp.model.persistence.PersistentAddressEntity;
import es.org.cxn.backapp.model.persistence.PersistentFederateStateEntity;
import es.org.cxn.backapp.model.persistence.payments.PaymentsCategory;
import es.org.cxn.backapp.model.persistence.user.PersistentUserEntity;
import es.org.cxn.backapp.model.persistence.user.UserProfile;
import es.org.cxn.backapp.model.persistence.user.UserType;
import es.org.cxn.backapp.repository.CountryEntityRepository;
import es.org.cxn.backapp.repository.CountrySubdivisionEntityRepository;
import es.org.cxn.backapp.repository.UserEntityRepository;
import es.org.cxn.backapp.service.EmailService;
import es.org.cxn.backapp.service.OrganizationSettingsService;
import es.org.cxn.backapp.service.PaymentsService;
import es.org.cxn.backapp.service.RoleService;
import es.org.cxn.backapp.service.UserService;
import es.org.cxn.backapp.service.dto.UserRegistrationDetailsDto;
import es.org.cxn.backapp.service.dto.UserServiceUpdateDto;
import es.org.cxn.backapp.service.exceptions.PaymentsServiceException;
import es.org.cxn.backapp.service.exceptions.UserServiceException;
import jakarta.mail.MessagingException;

/**
 * Default implementation of the {@link UserService}.
 *
 * @author Santiago Paz.
 *
 */
@Service
public final class DefaultUserService implements UserService {

    /**
     * Age limit for be SOCIO_ASPIRANTE.
     */
    public static final int AGE_LIMIT = 18;

    /**
     * Yearly amount of payment by SOCIO_ASPIRANTE.
     */
    public static final int SOCIO_ASPIRANTE_PAYMENT_AMOUNT = 20;

    /**
     * Yearly amount of payment by SOCIO_NUMERARIO.
     */
    public static final int SOCIO_NUMERARIO_PAYMENT_AMOUNT = 40;

    /**
     * User not found message for exception.
     */
    public static final String USER_NOT_FOUND_MESSAGE = "User not found.";

    /**
     * User with this email exists message for exception.
     */
    public static final String USER_EMAIL_EXISTS_MESSAGE = "User email already exists.";

    /**
     * User with this dni exists message for exception.
     */
    public static final String USER_DNI_EXISTS_MESSAGE = "User dni already exists.";

    /**
     * User password not match with provided message for exception.
     */
    public static final String USER_PASSWORD_NOT_MATCH = "User current password dont match.";

    /**
     * Logger for recording diagnostic and operational messages in
     * {@link DefaultUserService}.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultUserService.class);

    /**
     * Placeholder date used when the federation DNI has never been updated.
     */
    private static final LocalDate NO_DNI_UPDATE_DATE = LocalDate.of(1900, 2, 2);

    /**
     * Repository for the user entities handled by the service.
     */
    private final UserEntityRepository userRepository;

    /**
     * Repository for the country entities handled by the service.
     */
    private final CountryEntityRepository countryRepository;

    /**
     * Repository for the country subdivision entities handled by the service.
     */
    private final CountrySubdivisionEntityRepository countrySubdivisionRepo;

    /**
     * The email service for sending emails.
     */
    private final EmailService emailService;

    /**
     * The payments service for generating payments.
     */
    private final PaymentsService paymentsService;

    /**
     * The payments service for generating payments.
     */
    private final RoleService roleService;

    /**
     * The organization settings service for get organization info like member fees.
     */
    private final OrganizationSettingsService organizationSettingsService;

    /**
     * The password encoder.
     */
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Resolves the sponsoring member's full name for dependent family
     * registrations.
     *
     * @param userDetails registration details.
     * @return trimmed sponsor name, or {@code null} if the registration is
     *         independent.
     * @throws UserServiceException if the sponsor name is missing for a dependent.
     */
    private static String resolveSponsorFullName(final UserRegistrationDetailsDto userDetails)
            throws UserServiceException {
        if (!Boolean.TRUE.equals(userDetails.isDependentFamilyMember())) {
            return null;
        }

        final String sponsorFullName = userDetails.dependentSponsorFullName();

        if (sponsorFullName == null || sponsorFullName.isBlank()) {
            throw new UserServiceException("Dependent family member requires sponsor full name.");
        }

        return sponsorFullName.trim();
    }

    /**
     * Creates the user's persistent address.
     *
     * @param userDetails registration details containing address information.
     * @param user        user entity associated with the address.
     * @return initialized persistent address.
     * @throws UserServiceException if the country or subdivision cannot be found.
     */
    private PersistentAddressEntity createAddress(
            final UserRegistrationDetailsDto userDetails,
            final PersistentUserEntity user) throws UserServiceException {
        final var addressDetails = userDetails.addressDetails();

        final PersistentAddressEntity address = new PersistentAddressEntity();
        address.setApartmentNumber(addressDetails.apartmentNumber());
        address.setBuilding(addressDetails.building());
        address.setCity(addressDetails.city());
        address.setPostalCode(addressDetails.postalCode());
        address.setStreet(addressDetails.street());

        final var countryOptional = countryRepository.findById(addressDetails.countryNumericCode());
        if (countryOptional.isEmpty()) {
            throw new UserServiceException(
                    "Country with code: " + addressDetails.countryNumericCode() + " not found.");
        }
        address.setCountry(countryOptional.get());

        final var subdivisionOptional = countrySubdivisionRepo.findByName(
                addressDetails.countrySubdivisionName());
        if (subdivisionOptional.isEmpty()) {
            throw new UserServiceException(
                    "Country subdivision with code: " + addressDetails.countrySubdivisionName() + " not found.");
        }
        address.setCountrySubdivision(subdivisionOptional.get());

        address.setUser(user);

        return address;
    }

    /**
     * Creates the initial federation state for a newly registered user.
     *
     * @param dni user DNI.
     * @return initialized federation state.
     */
    private static PersistentFederateStateEntity createFederateState(final String dni) {
        final PersistentFederateStateEntity federateState = new PersistentFederateStateEntity();
        federateState.setUserDni(dni);
        federateState.setState(FederateState.NO_FEDERATE);
        federateState.setDniBackImageUrl("");
        federateState.setDniFrontImageUrl("");
        federateState.setAutomaticRenewal(false);
        federateState.setDniLastUpdate(NO_DNI_UPDATE_DATE);

        return federateState;
    }

    /**
     * Validates that the supplied password is not null or blank.
     *
     * @param password raw password.
     * @throws UserServiceException if the password is invalid.
     */
    private static void validatePassword(final String password) throws UserServiceException {
        if (password == null || password.isBlank()) {
            throw new UserServiceException("Password must not be null or blank.");
        }
    }

    /**
     * Validates that no user with the supplied DNI already exists.
     *
     * @param dni user DNI.
     * @throws UserServiceException if the DNI already exists.
     */
    private void validateUserDoesNotExist(final String dni) throws UserServiceException {
        if (userRepository.findByDni(dni).isPresent()) {
            throw new UserServiceException(USER_DNI_EXISTS_MESSAGE);
        }
    }

    /**
     * Validates that no user with the supplied email already exists.
     *
     * @param email normalized email address.
     * @throws UserServiceException if the email already exists.
     */
    private void validateEmailDoesNotExist(final String email) throws UserServiceException {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new UserServiceException(USER_EMAIL_EXISTS_MESSAGE);
        }
    }

    /**
     * Creates the user profile from the registration details.
     *
     * @param userDetails     registration details.
     * @param sponsorFullName sponsoring member's full name, if applicable.
     * @return initialized user profile.
     */
    private static UserProfile createUserProfile(
            final UserRegistrationDetailsDto userDetails,
            final String sponsorFullName) {
        final UserProfile userProfile = new UserProfile();
        userProfile.setName(userDetails.name());
        userProfile.setFirstSurname(userDetails.firstSurname());
        userProfile.setSecondSurname(userDetails.secondSurname());
        userProfile.setGender(userDetails.gender());
        userProfile.setBirthDate(userDetails.birthDate());
        userProfile.setDependentSponsorFullName(sponsorFullName);

        return userProfile;
    }

    /**
     * Converts a {@link UserEntity} to a {@link PersistentUserEntity} if the
     * provided entity is of the expected type.
     *
     * @param userEntity the {@link UserEntity} to be converted
     * @return the {@link PersistentUserEntity} instance if the provided entity is
     *         of the expected type
     * @throws UserServiceException if the provided entity is not an instance of
     *                              {@link PersistentUserEntity}
     */
    private static PersistentUserEntity asPersistentUserEntity(final UserEntity userEntity)
            throws UserServiceException {
        if (userEntity instanceof PersistentUserEntity persistentUserEntity) {
            return persistentUserEntity;
        } else {
            throw new UserServiceException("User entity is not of expected type.");
        }

    }

    /**
     * Constructs a DefaultUserService with the specified repositories and image
     * storage service.
     *
     * @param userRepo          The user repository {@link UserEntityRepository}
     *                          used for user-related operations.
     * @param roleServ          The role service {@link RoleService} used for
     *                          role-related operations.
     * @param countryRepo       The country repository
     *                          {@link CountryEntityRepository} used for
     *                          country-related
     *                          operations.
     * @param countrySubdivRepo The country subdivisions repository
     *                          {@link CountrySubdivisionEntityRepository} used for
     *                          country subdivision-related operations.
     * @param paymentsServ      The payments service.
     *
     * @param emailServ         The email service.
     *
     * @param passwordEncoder   The password enconder.
     *
     * @param orgSetServ        The organization settings service.
     * 
     * @throws NullPointerException if any of the provided repositories or services
     *                              are null.
     */
    public DefaultUserService(final UserEntityRepository userRepo, final CountryEntityRepository countryRepo,
            final CountrySubdivisionEntityRepository countrySubdivRepo, final EmailService emailServ,
            final PaymentsService paymentsServ, final RoleService roleServ,
            final BCryptPasswordEncoder passwordEncoder, OrganizationSettingsService orgSetServ) {
        super();
        this.userRepository = userRepo;
        this.countryRepository = countryRepo;
        this.countrySubdivisionRepo = countrySubdivRepo;
        this.emailService = emailServ;
        this.paymentsService = paymentsServ;
        this.roleService = roleServ;
        this.passwordEncoder = passwordEncoder;
        this.organizationSettingsService = orgSetServ;
    }

    /**
     * Checks whether the person born on the given date is currently under 18 years
     * old.
     *
     * @param birthDate birth date to evaluate against the current date, or
     *                  {@code null}
     * @return {@code true} if {@code birthDate} is non-null and the calculated age
     *         is strictly less than
     *         {@code AGE_LIMIT}, {@code false} otherwise
     */
    private static boolean checkAgeUnder18(final LocalDate birthDate) {
        if (birthDate == null) {
            return false;
        }
        final var today = LocalDate.now();
        final var age = Period.between(birthDate, today).getYears();
        return age < AGE_LIMIT;
    }

    /**
     * Ensures a birth date is provided for a dependent family member registration.
     *
     * @param birthDate birth date of the dependent family member
     * @throws UserServiceException if {@code birthDate} is {@code null}
     */
    private static void validateCanBeFamiliar(final LocalDate birthDate) throws UserServiceException {
        if (birthDate == null) {
            throw new UserServiceException("Birth date is required for dependent family members.");
        }
    }

    /**
     * Resolves the {@link UserType} for a member based on dependent family status,
     * sponsor details, and birth date.
     *
     * @param isDependentFamilyMember  whether the member is registered as a
     *                                 dependent family member
     * @param dependentSponsorFullName full name of the sponsoring member when
     *                                 registering as a dependent family member
     * @param birthDate                birth date used to validate family
     *                                 eligibility or determine minor status
     * @return {@link UserType#SOCIO_FAMILIAR} for valid dependent family members,
     *         {@link UserType#SOCIO_ASPIRANTE} if
     *         under 18, or {@link UserType#SOCIO_NUMERO} otherwise
     * @throws UserServiceException if a dependent family member lacks a sponsor
     *                              name or fails family eligibility checks
     */
    private static UserType resolveKindMember(
            final Boolean isDependentFamilyMember,
            final String dependentSponsorFullName,
            final LocalDate birthDate) throws UserServiceException {
        if (Boolean.TRUE.equals(isDependentFamilyMember)) {
            if (dependentSponsorFullName == null || dependentSponsorFullName.isBlank()) {
                throw new UserServiceException(
                        "Dependent sponsor full name is required for dependent family members.");
            }
            validateCanBeFamiliar(birthDate);
            return UserType.SOCIO_FAMILIAR;
        }
        return checkAgeUnder18(birthDate) ? UserType.SOCIO_ASPIRANTE : UserType.SOCIO_NUMERO;
    }

    /**
     * Validate change user kind member.
     *
     * @param userType kind of member to change.
     * @param user     The user entity.
     * @return true if can change false if not.
     */
    private static boolean validateKindMemberChange(final UserType userType, final UserEntity user) {
        final LocalDate birthDate = user.getProfile().getBirthDate();
        return switch (userType) {
            case SOCIO_NUMERO -> true;
            case SOCIO_ASPIRANTE -> checkAgeUnder18(birthDate);
            case SOCIO_HONORARIO -> true;
            case SOCIO_FAMILIAR -> true;
        };
    }

    @Override
    @Transactional
    public UserEntity acceptUserAsMember(final String userDni) throws UserServiceException {
        LOGGER.info("acceptUserAsMember: Inicio para userDni={}", sanitizeForLog(userDni));

        final var userEntity = findByDni(userDni);
        LOGGER.info("acceptUserAsMember: Usuario encontrado con email={}",
                sanitizeForLog(userEntity.getEmail()));

        validateCandidateRole(userEntity, userDni);
        LOGGER.info("acceptUserAsMember: Rol candidato validado para userDni={}",
                sanitizeForLog(userDni));

        final var updatedUser = changeUserRoleToSocio(userEntity);
        LOGGER.info("acceptUserAsMember: Rol cambiado a socio para userDni={}",
                sanitizeForLog(userDni));

        final var savedUser = userRepository.save(asPersistentUserEntity(updatedUser));
        LOGGER.info("acceptUserAsMember: Usuario guardado con éxito, email={}",
                sanitizeForLog(savedUser.getEmail()));

        // Llamada asíncrona a procesos posteriores
        LOGGER.info("acceptUserAsMember: Lanzando proceso asíncrono post-aceptación para userDni={}",
                sanitizeForLog(userDni));
        processPostAcceptAsync(savedUser);

        LOGGER.info("acceptUserAsMember: Método finalizado correctamente para userDni={}",
                sanitizeForLog(userDni));
        return savedUser;
    }

    @Override
    @Transactional
    public UserEntity add(final UserRegistrationDetailsDto userDetails)
            throws UserServiceException, PaymentsServiceException {
        final String dni = userDetails.dni();
        final String rawPassword = userDetails.password();

        validatePassword(rawPassword);
        validateUserDoesNotExist(dni);

        final String email = normalizeEmail(userDetails.email());
        validateEmailDoesNotExist(email);

        final String sponsorFullName = resolveSponsorFullName(userDetails);
        final UserType resolvedKindMember = resolveKindMember(
                userDetails.isDependentFamilyMember(),
                sponsorFullName,
                userDetails.birthDate());

        final UserProfile userProfile = createUserProfile(userDetails, sponsorFullName);
        final String encodedPassword = Objects.requireNonNull(
                passwordEncoder.encode(rawPassword),
                "Password encoder returned null.");

        final PersistentUserEntity user = PersistentUserEntity.builder()
                .dni(dni)
                .enabled(true)
                .password(encodedPassword)
                .profile(userProfile)
                .email(email)
                .kindMember(resolvedKindMember)
                .build();

        final PersistentAddressEntity address = createAddress(userDetails, user);
        user.setAddress(address);

        user.setFederateState(createFederateState(dni));
        final BigDecimal amount = switch (resolvedKindMember) {
            case SOCIO_ASPIRANTE -> organizationSettingsService.getCandidateMembershipFee();
            case SOCIO_NUMERO -> organizationSettingsService.getMembershipFee();
            default -> BigDecimal.ZERO;
        };

        final var savedUser = userRepository.save(user);

        if (amount.compareTo(BigDecimal.ZERO) > 0)
            paymentsService.createPayment(
                    amount,
                    PaymentsCategory.MEMBERSHIP_PAYMENT,
                    "Tasa cuota de socio.",
                    "Pago cuota socio",
                    dni);

        return savedUser;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserEntity changeKindMember(final String userEmail, final UserType newKindMember)
            throws UserServiceException {
        final var userEntity = findByEmail(userEmail);
        if (!validateKindMemberChange(newKindMember, userEntity)) {
            throw new UserServiceException("Cannot change the kind of member");
        }
        final var persistentUserEntity = asPersistentUserEntity(userEntity);
        persistentUserEntity.setKindMember(newKindMember);
        return userRepository.save(persistentUserEntity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = UserServiceException.class) // Ensure rollback on UserServiceException
    public UserEntity changeUserEmail(final String email, final String newEmail) throws UserServiceException {
        final var normalizedNewEmail = normalizeEmail(newEmail); // Normalize new email
        final var userWithNewEmail = userRepository.findByEmail(normalizedNewEmail);
        if (userWithNewEmail.isPresent()) {
            throw new UserServiceException("User with email: " + normalizedNewEmail + " exists.");
        }

        final var userEntity = findByEmail(email);
        userEntity.setEmail(normalizedNewEmail);
        // Guardar la entidad de usuario actualizada en la base de datos
        final var persistentUserEntity = asPersistentUserEntity(userEntity);

        try {
            // Attempt to save the updated user entity
            final var result = userRepository.save(persistentUserEntity);

            // Send the email about the email change
            emailService.sendChangeEmail(email, newEmail, result.getCompleteName());

            return result;
        } catch (DataAccessException e) {
            // Handle the failure to save the user entity (rollback happens automatically)
            throw new UserServiceException("Failed to save user entity after changing email.", e);
        } catch (MessagingException | IOException e) {
            // Handle the failure in sending the email and rollback the transaction
            // Rethrow as UserServiceException to trigger rollback
            throw new UserServiceException("Cannot send email to: " + email + " or " + newEmail + ".", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UserEntity changeUserPassword(final String email, final String currentPassword, final String newPassword)
            throws UserServiceException {
        final var userEntity = findByEmail(email);

        final String storedPassword = userEntity.getPassword();
        if (!passwordEncoder.matches(currentPassword, storedPassword)) {
            throw new UserServiceException(USER_PASSWORD_NOT_MATCH);
        }
        // new password hashed.
        final var hashedNewPassword = passwordEncoder.encode(newPassword);
        // Update user password with new user password hash.
        userEntity.setPassword(hashedNewPassword);
        final var persistentUserEntity = asPersistentUserEntity(userEntity);
        return userRepository.save(persistentUserEntity);

    }

    /**
     * Updates the user's assigned role to {@link UserRoleName#ROLE_SOCIO} using
     * their email address.
     *
     * @param userEntity user entity whose email identifies the account to update
     * @return the updated {@link UserEntity} with {@link UserRoleName#ROLE_SOCIO}
     *         assigned
     * @throws UserServiceException if changing the role in {@link RoleService}
     *                              fails
     */
    private UserEntity changeUserRoleToSocio(final UserEntity userEntity) throws UserServiceException {
        return roleService.changeUserRoles(userEntity.getEmail(), List.of(UserRoleName.ROLE_SOCIO));
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void delete(final String userEmail) throws UserServiceException {
        final var userEntity = findByEmail(userEmail);
        try {
            userRepository.delete((PersistentUserEntity) userEntity);
            emailService.sendDeletedUser(userEntity.getEmail(), userEntity.getCompleteName());
        } catch (Exception e) {
            throw new UserServiceException("Error sending email to user: " + userEntity.getDni(), e);
        }
    }

    @Override
    public UserEntity findByDni(final String value) throws UserServiceException {
        final Optional<PersistentUserEntity> entity;
        Objects.requireNonNull(value, "Received a null pointer as identifier");
        entity = userRepository.findByDni(value);
        if (entity.isEmpty()) {
            throw new UserServiceException(USER_NOT_FOUND_MESSAGE);
        }
        return entity.get();
    }

    @Override
    public UserEntity findByEmail(final String email) throws UserServiceException {
        Objects.requireNonNull(email, "Received a null pointer as identifier");
        final var normalizedEmail = normalizeEmail(email); // Normalize input
        final var result = userRepository.findByEmail(normalizedEmail);
        if (result.isEmpty()) {
            throw new UserServiceException(USER_NOT_FOUND_MESSAGE);
        }
        return result.get();
    }

    /**
     * Generates an annual membership payment for an accepted user according to
     * their {@link UserType}, skipping payment
     * creation when no fee applies.
     *
     * @param userEntity accepted user entity whose membership type and DNI
     *                   determine payment creation
     * @throws PaymentsServiceException if creating the membership payment in
     *                                  {@link PaymentsService} fails
     */
    private void generatePaymentForAcceptedUser(final UserEntity userEntity) throws PaymentsServiceException {

        final UserType kindMember = userEntity.getKindMember();
        BigDecimal amountOfPayment = null;

        switch (kindMember) {
            case SOCIO_ASPIRANTE:
                amountOfPayment = BigDecimal.valueOf(SOCIO_ASPIRANTE_PAYMENT_AMOUNT);
                break;
            case SOCIO_NUMERO:
                amountOfPayment = BigDecimal.valueOf(SOCIO_NUMERARIO_PAYMENT_AMOUNT);
                break;
            case SOCIO_FAMILIAR:
                break;
            case SOCIO_HONORARIO:
                // No payments required for these types
                return;
        }

        if (amountOfPayment != null) {
            paymentsService.createPayment(amountOfPayment, PaymentsCategory.MEMBERSHIP_PAYMENT,
                    "Pago cuota de socio para el año: " + LocalDate.now().getYear() + ".", "Cuota socio",
                    userEntity.getDni());
        }
    }

    @Override
    public List<UserEntity> getAll() {
        final var persistentUsers = userRepository.findAll();
        return new ArrayList<>(persistentUsers);
    }

    /**
     * Normalizes an email address by trimming surrounding whitespace and converting
     * it to lowercase.
     *
     * @param email raw email address to normalize, or {@code null}
     * @return trimmed lowercase email string, or {@code null} if {@code email} is
     *         {@code null}
     */
    private String normalizeEmail(final String email) {
        return email != null ? email.trim().toLowerCase(Locale.ROOT) : null;
    }

    /**
     * Asynchronously processes post-acceptance actions for a user.
     * <p>
     * This method is executed asynchronously using Spring's {@code @Async} support.
     * It performs two main tasks after a
     * user is accepted:
     * <ul>
     * <li>Sends a welcome email to the user's email address.</li>
     * <li>Generates a payment record for the accepted user.</li>
     * </ul>
     * All operations are wrapped in a try-catch block to handle and log any
     * exceptions without interrupting the
     * execution flow.
     *
     * @param user The {@link UserEntity} instance representing the accepted user.
     *             Must not be {@code null}.
     */
    @Async
    public void processPostAcceptAsync(final UserEntity user) {
        LOGGER.info("processPostAcceptAsync: Inicio para userDni={}", sanitizeForLog(user.getDni()));

        try {
            emailService.sendWelcome(user.getEmail(), user.getCompleteName());
            LOGGER.info("processPostAcceptAsync: Email de bienvenida enviado a {}",
                    sanitizeForLog(user.getEmail()));

            generatePaymentForAcceptedUser(user);
            LOGGER.info("processPostAcceptAsync: Pago generado para userDni={}",
                    sanitizeForLog(user.getDni()));

        } catch (Exception e) {
            LOGGER.error("Error en procesamiento asíncrono post-aceptación de usuario {}: {}",
                    sanitizeForLog(user.getDni()),
                    sanitizeForLog(e.getMessage()),
                    e);
        }

        LOGGER.info("processPostAcceptAsync: Finalizado para userDni={}", sanitizeForLog(user.getDni()));
    }

    @Override
    public void recoverPassword(final String userEmail, final String newPassword) throws UserServiceException {
        final var userEntity = findByEmail(userEmail);

        // new password hashed.
        final var hashedNewPassword = passwordEncoder.encode(newPassword);
        // Update user password with new user password hash.
        userEntity.setPassword(hashedNewPassword);
        final var persistentUserEntity = asPersistentUserEntity(userEntity);
        userRepository.save(persistentUserEntity);

    }

    @Transactional
    @Override
    public void unsubscribe(final String email, final String validationPass) throws UserServiceException {
        final Optional<PersistentUserEntity> userOptional;
        userOptional = userRepository.findByEmail(email);
        if (userOptional.isEmpty()) {
            throw new UserServiceException(USER_NOT_FOUND_MESSAGE);
        }
        final var userEntity = userOptional.get();

        if (passwordEncoder.matches(validationPass, userEntity.getPassword())) {
            userEntity.setEnabled(false);
            userEntity.setUnsubscribeDate(LocalDateTime.now());
            userRepository.save(userEntity);
            try {
                emailService.sendUnsubscribe(userEntity.getEmail(), userEntity.getCompleteName());
            } catch (MessagingException | IOException e) {
                throw new UserServiceException("Error sending email to user: " + userEntity.getDni(), e);
            }
        } else {
            throw new UserServiceException("Password provided is not valid.");
        }

    }

    @Transactional
    @Override
    public UserEntity update(final UserServiceUpdateDto userForm, final String userEmail) throws UserServiceException {
        final var userEntity = findByEmail(userEmail);

        final UserProfile userProfile = new UserProfile();
        userProfile.setName(userForm.name());
        userProfile.setFirstSurname(userForm.firstSurname());
        userProfile.setSecondSurname(userForm.secondSurname());
        userProfile.setBirthDate(userForm.birthDate());
        userProfile.setGender(userForm.gender());

        final boolean isDependent = Boolean.TRUE.equals(userForm.isDependentFamilyMember());
        final UserType resolvedKindMember = resolveKindMember(
                userForm.isDependentFamilyMember(),
                userForm.dependentSponsorFullName(),
                userForm.birthDate());
        final String sponsorFullName = isDependent ? userForm.dependentSponsorFullName().trim() : null;

        userProfile.setDependentSponsorFullName(sponsorFullName);
        userEntity.setProfile(userProfile);
        userEntity.setKindMember(resolvedKindMember);

        return userRepository.save(asPersistentUserEntity(userEntity));
    }

    /**
     * Validates that the user has {@link UserRoleName#ROLE_CANDIDATO_SOCIO} as
     * their single assigned role.
     *
     * @param userEntity user entity whose assigned roles are verified
     * @param userDni    DNI identifier included in the error message if validation
     *                   fails
     * @throws UserServiceException if the user does not have exclusively
     *                              {@link UserRoleName#ROLE_CANDIDATO_SOCIO}
     */
    private void validateCandidateRole(final UserEntity userEntity, final String userDni) throws UserServiceException {
        final var roles = userEntity.getRoles();
        if (roles.size() != 1 || !roles.iterator().next().getName().equals(UserRoleName.ROLE_CANDIDATO_SOCIO)) {
            throw new UserServiceException("User with dni: " + userDni + " must have only ROLE_CANDIDATO_SOCIO.");
        }
    }

}
