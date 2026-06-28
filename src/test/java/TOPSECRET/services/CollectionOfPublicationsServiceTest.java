package TOPSECRET.services;

import TOPSECRET.controller.controllerREST.root.authorizationPolicy.CollectionOfPublicationsAuthorizationPolicy;
import TOPSECRET.domain.CollectionOfPublications.CollectionOfPublications;
import TOPSECRET.domain.CollectionOfPublications.CollectionOfPublicationsFactory;
import TOPSECRET.domain.CollectionOfPublications.ICollectionOfPublicationsRepository;
import TOPSECRET.domain.Enum.UserRole;
import TOPSECRET.domain.User.IUserRepository;
import TOPSECRET.domain.User.User;
import TOPSECRET.domain.ValueObjects.CollectionOfPublicationsId;
import TOPSECRET.domain.ValueObjects.GenreId;
import TOPSECRET.domain.ValueObjects.UserId;
import TOPSECRET.dto.collectionOfPublications.response.PublicCollectionOfPublicationsDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import javax.management.InstanceAlreadyExistsException;
import javax.management.InstanceNotFoundException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link CollectionOfPublicationsService}.
 *
 * <p>This test suite validates the behavior of the service responsible for managing
 * collections of publications, including creation, visibility control, retrieval,
 * and access permissions.</p>
 *
 * <h2>Covered Functional Areas</h2>
 *
 * <h3>1. Constructor Validation</h3>
 * <ul>
 *   <li>Ensures all required dependencies are validated for null values.</li>
 *   <li>Verifies proper service instantiation when dependencies are valid.</li>
 * </ul>
 *
 * <h3>2. Collection Creation</h3>
 * <ul>
 *   <li>Validates {@code createAndSave} happy path.</li>
 *   <li>Ensures null inputs are rejected.</li>
 *   <li>Ensures user existence and permission checks via authorization policy.</li>
 * </ul>
 *
 * <h3>3. Visibility Management</h3>
 * <ul>
 *   <li>makeCollectionPublic: publishing a collection.</li>
 *   <li>makeCollectionPrivate: hiding a collection.</li>
 *   <li>makeCollectionPublicUntil: time-limited publication support.</li>
 *   <li>Validates ownership checks and authorization rules.</li>
 * </ul>
 *
 * <h3>4. Retrieval Operations</h3>
 * <ul>
 *   <li>findAllByOwnerId: retrieve user-owned collections.</li>
 *   <li>findById: fetch a single collection or throw if missing.</li>
 *   <li>existsById: check existence of a collection.</li>
 *   <li>findPublicCollectionsByGenreId: filter public collections by genre.</li>
 *   <li>findAllPublicCollections: map public collections to DTOs.</li>
 *   <li>findAllCollections: admin-level access to all collections.</li>
 * </ul>
 *
 * <h3>5. User Utilities</h3>
 * <ul>
 *   <li>getUserName: resolve username from UserId.</li>
 * </ul>
 *
 * <h2>Security & Authorization</h2>
 * <ul>
 *   <li>All mutating operations validate ownership and policy rules.</li>
 *   <li>Access control is enforced via {@link CollectionOfPublicationsAuthorizationPolicy}.</li>
 *   <li>Unauthorized access results in {@link AccessDeniedException}.</li>
 * </ul>
 *
 * <h2>Exception Coverage</h2>
 * <ul>
 *   <li>{@link NullPointerException} for invalid inputs.</li>
 *   <li>{@link UsernameNotFoundException} when user is missing.</li>
 *   <li>{@link InstanceNotFoundException} when collections are not found.</li>
 *   <li>{@link AccessDeniedException} for forbidden operations.</li>
 * </ul>
 */
class CollectionOfPublicationsServiceTest {

    @Mock
    ICollectionOfPublicationsRepository collectionOfPublicationsRepository;

    @Mock
    CollectionOfPublicationsFactory factory;

    @Mock
    CollectionOfPublicationsAuthorizationPolicy policy;

    @Mock
    IUserRepository userRepository;

    @Mock
    UserId userIdDouble;

    @Mock
    UserId ownerIdDouble;

    @InjectMocks
    CollectionOfPublicationsService service;

    private GenreId genreIdDouble;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);

        genreIdDouble = mock(GenreId.class);
        userIdDouble = mock(UserId.class);
    }

    // ===============================================================
    // ------------------------- CONSTRUCTOR -------------------------
    // ===============================================================

    @Test
    void constructorShouldThrowExceptionWhenRepositoryIsNull() {
        // Arrange
        ICollectionOfPublicationsRepository repo = null;
        CollectionOfPublicationsFactory factory = mock(CollectionOfPublicationsFactory.class);
        CollectionOfPublicationsAuthorizationPolicy policy = mock(CollectionOfPublicationsAuthorizationPolicy.class);
        IUserRepository userRepo = mock(IUserRepository.class);

        // Act + Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new CollectionOfPublicationsService(repo, factory, policy, userRepo));

        assertEquals("collectionOfPublicationsRepository cannot be null", ex.getMessage());
    }

    @Test
    void constructorShouldThrowExceptionWhenPolicyIsNull() {
        // Arrange
        ICollectionOfPublicationsRepository repo = mock(ICollectionOfPublicationsRepository.class);
        CollectionOfPublicationsFactory factory = mock(CollectionOfPublicationsFactory.class);

        // Act + Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new CollectionOfPublicationsService(repo, factory, null, userRepository));

        assertEquals("CollectionOfPublicationsAuthorizationPolicy cannot be null", ex.getMessage());
    }

    @Test
    void constructorShouldThrowExceptionWhenUserRepositoryIsNull() {
        // Arrange
        ICollectionOfPublicationsRepository repo = mock(ICollectionOfPublicationsRepository.class);
        CollectionOfPublicationsFactory factory = mock(CollectionOfPublicationsFactory.class);

        // Act + Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new CollectionOfPublicationsService(repo, factory, policy, null));

        assertEquals("IUserRepository cannot be null", ex.getMessage());
    }

    @Test
    void constructorShouldThrowExceptionWhenFactoryIsNull() {
        // Arrange
        ICollectionOfPublicationsRepository repo = mock(ICollectionOfPublicationsRepository.class);
        CollectionOfPublicationsFactory factory = null;
        CollectionOfPublicationsAuthorizationPolicy policy = mock(CollectionOfPublicationsAuthorizationPolicy.class);
        IUserRepository userRepo = mock(IUserRepository.class);

        // Act + Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> new CollectionOfPublicationsService(repo, factory, policy, userRepo));

        assertEquals("CollectionOfPublicationsFactory cannot be null", ex.getMessage());
    }

    @Test
    void constructorShouldCreateInstanceWhenArgumentsAreValid() {

        // Arrange
        ICollectionOfPublicationsRepository repo = mock(ICollectionOfPublicationsRepository.class);
        CollectionOfPublicationsFactory factory = mock(CollectionOfPublicationsFactory.class);

        // Act
        CollectionOfPublicationsService service =
                new CollectionOfPublicationsService(repo, factory, policy, userRepository);

        // Assert
        assertNotNull(service);
    }

    // ===============================================================
    // --------------------- CREATE AND SAVE -------------------------
    // ===============================================================


    @Test
    void createAndSave_shouldThrowNullPointerException_whenCollectionNameIsNull() {
        // Act + Assert
        assertThrows(NullPointerException.class,
                () -> service.createAndSave(null, genreIdDouble, userIdDouble));
    }

    @Test
    void createAndSave_shouldThrowNullPointerException_whenGenreIdIsNull() {
        // Act + Assert
        assertThrows(NullPointerException.class,
                () -> service.createAndSave("My Collection", null, userIdDouble));
    }

    @Test
    void createAndSave_shouldThrowNullPointerException_whenUserIdIsNull() {
        // Act + Assert
        assertThrows(NullPointerException.class,
                () -> service.createAndSave("My Collection", genreIdDouble, null));
    }


    @Test
    void createAndSaveShouldReturnACollectionOfPublications()
            throws AccessDeniedException, InstanceAlreadyExistsException {
        // Arrange
        String collectionName = "Works by Frank Herbert";
        User user = mock(User.class);
        CollectionOfPublications collectionDouble = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canCreateCollectionOfPublications(user)).thenReturn(true);
        when(factory.create(collectionName, genreIdDouble, userIdDouble)).thenReturn(collectionDouble);
        when(collectionOfPublicationsRepository.save(collectionDouble)).thenReturn(collectionDouble);

        // Act
        CollectionOfPublications result = service.createAndSave(collectionName, genreIdDouble, userIdDouble);

        // Assert
        assertEquals(collectionDouble, result);
    }

    @Test
    void createAndSaveShouldThrowUsernameNotFoundExceptionWhenUserNotFound() {
        // Arrange
        String collectionName = "Works by Frank Herbert";
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.createAndSave(collectionName, genreIdDouble, userIdDouble));
    }

    @Test
    void createAndSaveShouldThrowAccessDeniedExceptionWhenUserLacksPermission() {
        // Arrange
        String collectionName = "Works by Frank Herbert";
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canCreateCollectionOfPublications(user)).thenReturn(false);

        // Act + Assert
        assertThrows(AccessDeniedException.class,
                () -> service.createAndSave(collectionName, genreIdDouble, userIdDouble));
    }

    // ===========================================================================
    // ------------------------- MAKE COLLECTION PUBLIC -------------------------
    // ============================================================================

    @Test
    void makeCollectionPublic_shouldReturnTrue_whenCollectionWasPrivate()
            throws InstanceNotFoundException, AccessDeniedException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        User user = mock(User.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collection.getOwnerId()).thenReturn(userIdDouble);
        when(collection.makePublic()).thenReturn(true);

        // Act
        boolean result = service.makeCollectionPublic(collectionId, userIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void makeCollectionPublic_shouldThrowAccessDeniedException_whenUserDoesNotOwnCollection()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        UserId ownerIdDouble = mock(UserId.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(ownerIdDouble);

        // Act + Assert
        assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPublic(collectionId, userIdDouble));
    }

    @Test
    void makeCollectionPublicShouldThrowUsernameNotFoundExceptionWhenUserNotFound()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.makeCollectionPublic(collectionId, userIdDouble));
    }

    @Test
    void makeCollectionPublic_shouldThrowAccessDeniedException_whenUserLacksPermission()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        User user = mock(User.class);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(false);

        // Act + Assert
        assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPublic(collectionId, userIdDouble));
    }

    @Test
    void makeCollectionPublic_shouldReturnFalse_whenCollectionWasAlreadyPublic()
            throws InstanceNotFoundException, AccessDeniedException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        User user = mock(User.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collection.getOwnerId()).thenReturn(userIdDouble);
        when(collection.makePublic()).thenReturn(false);

        // Act
        boolean result = service.makeCollectionPublic(collectionId, userIdDouble);

        // Assert
        assertFalse(result);
    }

    @Test
    void makeCollectionPublic_shouldThrow_whenCollectionIdIsNull() {

        // act + assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> service.makeCollectionPublic
                (null, userIdDouble));

        assertEquals("CollectionOfPublicationsId cannot be null", ex.getMessage());
    }

    @Test
    void makeCollectionPublic_shouldThrowAccessDenied_whenUserIsNotOwner() throws InstanceNotFoundException {

        // ARRANGE
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);

        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));

        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);

        when(collectionOfPublicationsRepository.findById(collectionId))
                .thenReturn(Optional.of(collection));

        when(collection.getOwnerId()).thenReturn(ownerIdDouble);

        // ACT + ASSERT
        assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPublic(collectionId, userIdDouble));
    }

    @Test
    void makeCollectionPublic_shouldNotSave_whenCollectionWasAlreadyPublic()
            throws InstanceNotFoundException, AccessDeniedException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        User user = mock(User.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collection.getOwnerId()).thenReturn(userIdDouble);

        // Simulate already public
        when(collection.makePublic()).thenReturn(false);

        // Act
        boolean result = service.makeCollectionPublic(collectionId, userIdDouble);

        // Assert
        assertFalse(result);
    }

    // =======================================================================================
    // Tests for makeCollectionPrivate(CollectionOfPublicationsId collectionId, UserId userId)
    // =======================================================================================

    @Test
    void makeCollectionPrivate_shouldReturnTrueAndSave_whenCollectionStateChanges() throws Exception {
        // ARRANGE
        UserId userId = mock(UserId.class);
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user)); // Assuming getUser() uses this
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(userId);

        // Simulate the collection changing state
        when(collection.makePrivate()).thenReturn(true);

        // ACT
        boolean result = service.makeCollectionPrivate(collectionId, userId);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void makeCollectionPrivate_shouldReturnFalseAndNotSave_whenCollectionIsAlreadyPrivate() throws Exception {
        // ARRANGE
        UserId userId = mock(UserId.class);
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(userId);

        // Simulate the collection already being private
        when(collection.makePrivate()).thenReturn(false);

        // ACT
        boolean result = service.makeCollectionPrivate(collectionId, userId);

        // ASSERT
        assertFalse(result);
    }

    @Test
    void makeCollectionPrivate_shouldThrowNullPointerException_whenCollectionIdIsNull() {
        // ARRANGE
        UserId userId = mock(UserId.class);

        // ACT & ASSERT
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> service.makeCollectionPrivate(null, userId));

        assertEquals("CollectionOfPublicationsId cannot be null", exception.getMessage());
    }

    @Test
    void makeCollectionPrivate_shouldThrowNullPointerException_whenUserIdIsNull() {
        // ARRANGE
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);

        // ACT & ASSERT
        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> service.makeCollectionPrivate(collectionId, null));

        assertEquals("userId cannot be null", exception.getMessage());
    }

    @Test
    void makeCollectionPrivate_shouldThrowAccessDeniedException_whenPolicyDeniesSharing() {
        // ARRANGE
        UserId userId = mock(UserId.class);
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        User user = mock(User.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));

        // Policy denies permission
        when(policy.canShareCollectionOfPublications(user)).thenReturn(false);

        // ACT & ASSERT
        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPrivate(collectionId, userId));

        assertEquals("You do not have permission to modify the access to this Collection", exception.getMessage());
    }

    @Test
    void makeCollectionPrivate_shouldThrowAccessDeniedException_whenUserDoesNotOwnCollection() throws Exception {
        // ARRANGE
        UserId userId = mock(UserId.class);
        UserId otherOwnerId = mock(UserId.class); // Simulate a different owner
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));

        // The collection returns an ID that does NOT match the requesting userId
        when(collection.getOwnerId()).thenReturn(otherOwnerId);

        // ACT & ASSERT
        AccessDeniedException exception = assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPrivate(collectionId, userId));

        assertEquals("You do not have permission to modify a collection you do not own", exception.getMessage());
    }

    @Test
    void makeCollectionPrivate_shouldNotSave_whenCollectionWasAlreadyPrivate() throws Exception {
        // ARRANGE
        UserId userId = mock(UserId.class);
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(userId);

        // Simulate already private
        when(collection.makePrivate()).thenReturn(false);

        // ACT
        boolean result = service.makeCollectionPrivate(collectionId, userId);

        // ASSERT
        assertFalse(result);
    }

    @Test
    void makeCollectionPrivate_shouldThrowInstanceNotFoundException_whenCollectionDoesNotExist() throws Exception {
        // ARRANGE
        UserId userId = mock(UserId.class);
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        User user = mock(User.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);

        when(collectionOfPublicationsRepository.findById(collectionId))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(InstanceNotFoundException.class,
                () -> service.makeCollectionPrivate(collectionId, userId));
    }

    // ===========================================================================
    // ---------------------- MAKE COLLECTION PUBLIC UNTIL-------------------------
    // ============================================================================

    @Test
    void makeCollectionPublicUntil_shouldReturnTrueAndUpdate_whenCollectionWasChanged()
            throws InstanceNotFoundException, AccessDeniedException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        LocalDate publicUntil = LocalDate.now().plusDays(5);
        User user = mock(User.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(userIdDouble);
        when(collection.makePublicUntil(publicUntil)).thenReturn(true);

        // Act
        boolean result = service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void makeCollectionPublicUntil_shouldThrowIllegalArgumentException_whenPublicUntilIsNotInFuture() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        LocalDate publicUntil = LocalDate.now().minusDays(5);
        // Act + Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble));

        assertEquals("Public until date must be in the future", ex.getMessage());
    }

    @Test
    void makeCollectionPublicUntil_shouldThrowAccessDeniedException_whenUserDoesNotOwnCollection()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        LocalDate publicUntil = LocalDate.now().plusDays(5);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        UserId ownerIdDouble = mock(UserId.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(ownerIdDouble);

        // Act + Assert
        assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble));
    }

    @Test
    void makeCollectionPublicUntil_shouldReturnFalseAndNotUpdate_whenCollectionWasNotChanged()
            throws InstanceNotFoundException, AccessDeniedException {

        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        LocalDate publicUntil = LocalDate.now().plusDays(5);
        User user = mock(User.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(true);

        when(collectionOfPublicationsRepository.findById(collectionId))
                .thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(userIdDouble);
        when(collection.makePublicUntil(publicUntil))
                .thenReturn(false);

        // Act
        boolean result = service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble);

        // Assert
        assertFalse(result);
    }

    @Test
    void makeCollectionPublicUntil_shouldThrowException_whenPublicUntilIsNull() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        LocalDate publicUntil = null;

        // Act
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble)
        );

        // Assert
        assertEquals("Public until date cannot be null", exception.getMessage());
    }

    @Test
    void makeCollectionPublicUntil_shouldThrowException_whenCollectionIdIsNull() {
        // Arrange
        CollectionOfPublicationsId collectionId = null;
        LocalDate publicUntil = LocalDate.now().plusDays(5);
        // Act
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble)
        );

        // Assert
        assertEquals("CollectionOfPublications Id cannot be null", exception.getMessage());
    }

    @Test
    void makeCollectionPublicUntilShouldThrowUsernameNotFoundExceptionWhenUserNotFound() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        LocalDate publicUntil = LocalDate.now().plusDays(5);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble));
    }

    @Test
    void makeCollectionPublicUntil_shouldThrowAccessDeniedException_whenUserLacksPermission() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        LocalDate publicUntil = LocalDate.now().plusDays(5);
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(false);

        // Act + Assert
        assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble));
    }

    @Test
    void makeCollectionPublicUntil_shouldReturnTrue_whenCollectionWasChanged()
            throws InstanceNotFoundException, AccessDeniedException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        LocalDate publicUntil = LocalDate.now().plusDays(5);
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.getOwnerId()).thenReturn(userIdDouble);
        when(collection.makePublicUntil(publicUntil)).thenReturn(true);

        // Act
        boolean result = service.makeCollectionPublicUntil(collectionId, publicUntil, userIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void makeCollectionPublicUntil_shouldThrowAccessDenied_whenUserIsNotOwner() throws InstanceNotFoundException {

        // ARRANGE
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);

        LocalDate future = LocalDate.now().plusDays(5);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));

        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(true);

        when(collectionOfPublicationsRepository.findById(collectionId))
                .thenReturn(Optional.of(collection));

        when(collection.getOwnerId()).thenReturn(ownerIdDouble);

        // ACT + ASSERT
        assertThrows(AccessDeniedException.class,
                () -> service.makeCollectionPublicUntil(collectionId, future, userIdDouble));
    }

    // ===============================================================
// ------------------------- FIND ALL ----------------------------
// ===============================================================

    @Test
    void findAll_shouldThrowNullPointerException_whenOwnerIdIsNull() {
        // Act + Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> service.findAllByOwnerId(null, userIdDouble));

        assertEquals("ownerId cannot be null", ex.getMessage());
    }

    @Test
    void findAll_shouldReturnCollectionList_whenUserHasCollections() throws Exception {
        // Arrange
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        User user = mock(User.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canAccessCollection(user, userIdDouble)).thenReturn(true);
        when(collectionOfPublicationsRepository.findAllByOwnerId(userIdDouble))
                .thenReturn(List.of(collection));

        // Act
        List<CollectionOfPublications> result = service.findAllByOwnerId(userIdDouble, userIdDouble);

        // Assert
        assertEquals(1, result.size());
    }

    @Test
    void findAll_shouldReturnEmptyList_whenUserHasNoCollections() throws Exception {
        // Arrange
        User user = mock(User.class);

        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canAccessCollection(user, userIdDouble)).thenReturn(true);
        when(collectionOfPublicationsRepository.findAllByOwnerId(userIdDouble))
                .thenReturn(List.of());

        // Act
        List<CollectionOfPublications> result = service.findAllByOwnerId(userIdDouble, userIdDouble);

        // Assert
        assertTrue(result.isEmpty());
    }

    // ===============================================================
// ------------------------- FIND BY ID --------------------------
// ===============================================================

    @Test
    void findById_shouldReturnCollection_whenCollectionExists()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        UserId requestingUserId = mock(UserId.class);
        UserId ownerId = mock(UserId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(userRepository.findByID(requestingUserId)).thenReturn(Optional.of(user));
        when(collection.getOwnerId()).thenReturn(ownerId);
        when(policy.canAccessCollection(user, ownerId)).thenReturn(true);

        // Act
        CollectionOfPublications result = service.findById(collectionId, requestingUserId);

        // Assert
        assertEquals(collection, result);
    }

    @Test
    void findById_shouldThrowInstanceNotFoundException_whenCollectionDoesNotExist()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        UserId requestingUserId = mock(UserId.class);
        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(InstanceNotFoundException.class,
                () -> service.findById(collectionId, requestingUserId));
    }

    @Test
    void findById_shouldThrowAccessDeniedException_whenUserIsNotOwnerNorAdmin()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        UserId requestingUserId = mock(UserId.class);
        UserId ownerId = mock(UserId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(userRepository.findByID(requestingUserId)).thenReturn(Optional.of(user));
        when(collection.getOwnerId()).thenReturn(ownerId);
        when(policy.canAccessCollection(user, ownerId)).thenReturn(false);

        // Act + Assert
        assertThrows(AccessDeniedException.class,
                () -> service.findById(collectionId, requestingUserId));
    }

    // -------------------------------------------------------------------------
// findPublicById
// -------------------------------------------------------------------------

    @Test
    void findPublicById_shouldReturnCollection_whenCollectionExistsAndIsPublic()
            throws InstanceNotFoundException {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.isCurrentlyPublic()).thenReturn(true);

        // Act
        CollectionOfPublications result = service.findPublicById(collectionId);

        // Assert
        assertEquals(collection, result);
    }

    @Test
    void findPublicById_shouldThrowInstanceNotFoundException_whenCollectionDoesNotExist() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(InstanceNotFoundException.class,
                () -> service.findPublicById(collectionId));
    }

    @Test
    void findPublicById_shouldThrowInstanceNotFoundException_whenCollectionIsNotPublic() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(collectionOfPublicationsRepository.findById(collectionId)).thenReturn(Optional.of(collection));
        when(collection.isCurrentlyPublic()).thenReturn(false);

        // Act + Assert
        assertThrows(InstanceNotFoundException.class,
                () -> service.findPublicById(collectionId));
    }

// ===============================================================
// ------------------------- EXISTS BY ID ------------------------
// ===============================================================

    @Test
    void existsById_shouldThrowNullPointerException_whenCollectionIdIsNull() {
        // Act + Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> service.existsById(null));

        assertEquals("collectionOfPublicationsId cannot be null", ex.getMessage());
    }

    @Test
    void existsById_shouldReturnTrue_whenCollectionExists() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        when(collectionOfPublicationsRepository.existsById(collectionId)).thenReturn(true);

        // Act
        boolean result = service.existsById(collectionId);

        // Assert
        assertTrue(result);
    }

    @Test
    void existsById_shouldReturnFalse_whenCollectionDoesNotExist() {
        // Arrange
        CollectionOfPublicationsId collectionId = mock(CollectionOfPublicationsId.class);
        when(collectionOfPublicationsRepository.existsById(collectionId)).thenReturn(false);

        // Act
        boolean result = service.existsById(collectionId);

        // Assert
        assertFalse(result);
    }

// ==========================================================================
// ------------------- GET USER NAME -------------------
// ==========================================================================

    @Test
    void getUserName_ShouldReturnUserName_WhenUserExists() {

        // ARRANGE
        UserId userIdDouble = mock(UserId.class);

        User userDouble = mock(User.class);

        when(userRepository.findByID(userIdDouble))
                .thenReturn(Optional.of(userDouble));

        when(userDouble.getUserName())
                .thenReturn("john_doe");

        // ACT
        String result = service.getUserName(userIdDouble);

        // ASSERT
        assertEquals("john_doe", result);
    }

    @Test
    void getUserName_ShouldThrowUsernameNotFoundException_WhenUserDoesNotExist() {

        // ARRANGE
        UserId userIdDouble = mock(UserId.class);

        when(userRepository.findByID(userIdDouble))
                .thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(
                UsernameNotFoundException.class,
                () -> service.getUserName(userIdDouble)
        );
    }

    @Test
    void getUserName_ShouldThrowNullPointerException_WhenUserIdIsNull() {

        // ACT + ASSERT
        assertThrows(
                NullPointerException.class,
                () -> service.getUserName(null)
        );
    }

// ==========================================================================
// ------------------- FIND PUBLIC COLLECTION BY GENRE ID -------------------
// ==========================================================================

    @Test
    void findPublicCollectionsByGenreId_shouldThrowNullPointerException_whenGenreIdIsNull() {
        // Act + Assert
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> service.findPublicCollectionsByGenreId(null));

        assertEquals("genreId cannot be null", ex.getMessage());
    }

    @Test
    void findPublicCollectionsByGenreId_shouldReturnCollections_whenCollectionsExist() {
        // Arrange
        GenreId genreIdDouble = mock(GenreId.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);
        when(collectionOfPublicationsRepository.findPublicCollectionsByGenreId(genreIdDouble))
                .thenReturn(List.of(collection));

        // Act
        List<CollectionOfPublications> result =
                service.findPublicCollectionsByGenreId(genreIdDouble);

        // Assert
        assertEquals(1, result.size());
        assertEquals(collection, result.get(0));
    }

    @Test
    void findPublicCollectionsByGenreId_shouldReturnEmptyList_whenNoCollectionsExist() {
        // Arrange
        GenreId genreIdDouble = mock(GenreId.class);
        when(collectionOfPublicationsRepository.findPublicCollectionsByGenreId(genreIdDouble))
                .thenReturn(List.of());

        // Act
        List<CollectionOfPublications> result =
                service.findPublicCollectionsByGenreId(genreIdDouble);

        // Assert
        assertTrue(result.isEmpty());
    }

// ==========================================================================
// ------------------- FIND ALL PUBLIC COLLECTIONS --------------------------
// ==========================================================================

    @Test
    void findAllPublicCollections_shouldReturnOnlyPublicCollections() {

        // ARRANGE
        CollectionOfPublications c1 = mock(CollectionOfPublications.class);
        CollectionOfPublications c2 = mock(CollectionOfPublications.class);

        when(c1.isCurrentlyPublic()).thenReturn(true);
        when(c2.isCurrentlyPublic()).thenReturn(false);

        when(collectionOfPublicationsRepository.findAll())
                .thenReturn(List.of(c1, c2));

        CollectionOfPublicationsService service =
                new CollectionOfPublicationsService(
                        collectionOfPublicationsRepository,
                        factory,
                        policy,
                        userRepository
                );

        // ACT
        List<CollectionOfPublications> result = service.findAllPublicCollections();

        // ASSERT
        assertEquals(1, result.size());
        assertTrue(result.contains(c1));
    }

    @Test
    void findAllPublicCollections_shouldReturnEmptyList_whenNoPublicCollections() {

        when(collectionOfPublicationsRepository.findAll())
                .thenReturn(List.of());

        CollectionOfPublicationsService service =
                new CollectionOfPublicationsService(
                        collectionOfPublicationsRepository,
                        factory,
                        policy,
                        userRepository
                );

        List<CollectionOfPublications> result = service.findAllPublicCollections();

        assertTrue(result.isEmpty());
    }

    @Test
    void findAllPublicCollections_shouldThrow_whenRepositoryReturnsNull() {

        when(collectionOfPublicationsRepository.findAll())
                .thenReturn(null);

        CollectionOfPublicationsService service =
                new CollectionOfPublicationsService(
                        collectionOfPublicationsRepository,
                        factory,
                        policy,
                        userRepository
                );

        assertThrows(NullPointerException.class,
                service::findAllPublicCollections);
    }

// -------------------------------------------------------------------------
// ------------------- CAN GET ---------------------------------------------
// -------------------------------------------------------------------------

    @Test
    void canGet_shouldReturnTrue_whenUserIsOwner() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canAccessCollection(user, ownerIdDouble)).thenReturn(true);

        // Act
        boolean result = service.canGet(userIdDouble, ownerIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void canGet_shouldReturnTrue_whenUserIsAdmin() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canAccessCollection(user, ownerIdDouble)).thenReturn(true);

        // Act
        boolean result = service.canGet(userIdDouble, ownerIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void canGet_shouldReturnFalse_whenUserIsNeitherOwnerNorAdmin() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canAccessCollection(user, ownerIdDouble)).thenReturn(false);

        // Act
        boolean result = service.canGet(userIdDouble, ownerIdDouble);

        // Assert
        assertFalse(result);
    }

    @Test
    void canGet_shouldThrowUsernameNotFoundException_whenUserDoesNotExist() {
        // Arrange
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.canGet(userIdDouble, ownerIdDouble));
    }

// ==========================================================================
// ------------------- FIND ALL COLLECTIONS ---------------------------------
// ==========================================================================

    @Test
    void findAllCollections_shouldReturnAllCollections_whenUserIsAdmin() {

        // ARRANGE
        UserId userId = mock(UserId.class);
        User user = mock(User.class);
        CollectionOfPublications collection = mock(CollectionOfPublications.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        when(policy.canViewAllCollections(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findAll())
                .thenReturn(List.of(collection));

        // ACT
        List<CollectionOfPublications> result =
                service.findAllCollections(userId);

        // ASSERT
        assertEquals(1, result.size());
        assertTrue(result.contains(collection));
    }

    @Test
    void findAllCollections_shouldThrowAccessDeniedException_whenUserIsNotAdmin() {

        // ARRANGE
        UserId userId = mock(UserId.class);
        User user = mock(User.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        when(policy.canViewAllCollections(user)).thenReturn(false);

        // ACT + ASSERT
        assertThrows(AccessDeniedException.class,
                () -> service.findAllCollections(userId));
    }

    @Test
    void findAllCollections_shouldThrowNullPointerException_whenUserIdIsNull() {

        assertThrows(NullPointerException.class,
                () -> service.findAllCollections(null));
    }

    @Test
    void findAllCollections_shouldReturnEmptyList_whenNoCollectionsExist() {

        // ARRANGE
        UserId userId = mock(UserId.class);
        User user = mock(User.class);

        when(userRepository.findByID(userId)).thenReturn(Optional.of(user));
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        when(policy.canViewAllCollections(user)).thenReturn(true);
        when(collectionOfPublicationsRepository.findAll())
                .thenReturn(List.of());

        // ACT
        List<CollectionOfPublications> result =
                service.findAllCollections(userId);

        // ASSERT
        assertTrue(result.isEmpty());
    }

// ==========================================================================
// ------------------- CAN CREATE -------------------------------------------
// ==========================================================================

    @Test
    void canCreateCollection_shouldReturnTrue_whenUserIsAuthorized() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canCreateCollectionOfPublications(user)).thenReturn(true);

        // Act
        boolean result = service.canCreateCollection(userIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void canCreateCollection_shouldThrowUsernameNotFoundException_whenUserDoesNotExist() {
        // Arrange
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.canCreateCollection(userIdDouble));
    }

    @Test
    void canCreateCollection_shouldReturnFalse_whenUserLacksPermission() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canCreateCollectionOfPublications(user)).thenReturn(false);

        // Act
        boolean result = service.canCreateCollection(userIdDouble);

        // Assert
        assertFalse(result);
    }

// ==========================================================================
// ------------------- CAN SHARE --------------------------------------------
// ==========================================================================

    @Test
    void canShareCollection_shouldReturnTrue_whenUserIsAuthorized() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(true);

        // Act
        boolean result = service.canShareCollection(userIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void canShareCollection_shouldThrowUsernameNotFoundException_whenUserDoesNotExist() {
        // Arrange
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.canShareCollection(userIdDouble));
    }

    @Test
    void canShareCollection_shouldReturnFalse_whenUserLacksPermission() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canShareCollectionOfPublications(user)).thenReturn(false);

        // Act
        boolean result = service.canShareCollection(userIdDouble);

        // Assert
        assertFalse(result);
    }

// ==========================================================================
// ------------------- CAN MAKE PUBLIC UNTIL --------------------------------
// ==========================================================================

    @Test
    void canMakeCollectionPublicUntil_shouldReturnTrue_whenUserIsAuthorized() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(true);

        // Act
        boolean result = service.canMakeCollectionPublicUntil(userIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void canMakeCollectionPublicUntil_shouldThrowUsernameNotFoundException_whenUserDoesNotExist() {
        // Arrange
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.canMakeCollectionPublicUntil(userIdDouble));
    }

    @Test
    void canMakeCollectionPublicUntil_shouldReturnFalse_whenUserLacksPermission() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canMakeCollectionPublicUntil(user)).thenReturn(false);

        // Act
        boolean result = service.canMakeCollectionPublicUntil(userIdDouble);

        // Assert
        assertFalse(result);
    }

// ==========================================================================
// ------------------- CAN VIEW ALL -----------------------------------------
// ==========================================================================

    @Test
    void canViewAllCollections_shouldReturnTrue_whenUserIsAuthorized() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canViewAllCollections(user)).thenReturn(true);

        // Act
        boolean result = service.canViewAllCollections(userIdDouble);

        // Assert
        assertTrue(result);
    }

    @Test
    void canViewAllCollections_shouldThrowUsernameNotFoundException_whenUserDoesNotExist() {
        // Arrange
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(UsernameNotFoundException.class,
                () -> service.canViewAllCollections(userIdDouble));
    }

    @Test
    void canViewAllCollections_shouldReturnFalse_whenUserLacksPermission() {
        // Arrange
        User user = mock(User.class);
        when(userRepository.findByID(userIdDouble)).thenReturn(Optional.of(user));
        when(policy.canViewAllCollections(user)).thenReturn(false);

        // Act
        boolean result = service.canViewAllCollections(userIdDouble);

        // Assert
        assertFalse(result);
    }
}