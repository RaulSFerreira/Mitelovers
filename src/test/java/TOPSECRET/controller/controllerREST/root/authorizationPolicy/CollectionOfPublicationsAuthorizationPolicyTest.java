package TOPSECRET.controller.controllerREST.root.authorizationPolicy;

import TOPSECRET.domain.Enum.UserRole;
import TOPSECRET.domain.User.User;
import TOPSECRET.domain.ValueObjects.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CollectionOfPublicationsAuthorizationPolicy}.
 */
@ExtendWith(MockitoExtension.class)
class CollectionOfPublicationsAuthorizationPolicyTest {

    @InjectMocks
    private CollectionOfPublicationsAuthorizationPolicy policy;

    // -------------------------------------------------------------------------
    // canCreateCollectionOfPublications
    // -------------------------------------------------------------------------

    @Test
    void canCreateCollectionOfPublications_shouldReturnTrue_whenUserHasNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        // ACT
        boolean result = policy.canCreateCollectionOfPublications(user);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void canCreateCollectionOfPublications_shouldReturnFalse_whenUserDoesNotHaveNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        // ACT
        boolean result = policy.canCreateCollectionOfPublications(user);

        // ASSERT
        assertFalse(result);
    }

    @Test
    void canCreateCollectionOfPublications_shouldReturnFalse_whenUserHasNoRoles() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of());

        // ACT
        boolean result = policy.canCreateCollectionOfPublications(user);

        // ASSERT
        assertFalse(result);
    }

    // -------------------------------------------------------------------------
    // canShareCollectionOfPublications
    // -------------------------------------------------------------------------

    @Test
    void canShareCollectionOfPublications_shouldReturnTrue_whenUserHasNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        // ACT
        boolean result = policy.canShareCollectionOfPublications(user);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void canShareCollectionOfPublications_shouldReturnFalse_whenUserDoesNotHaveNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        // ACT
        boolean result = policy.canShareCollectionOfPublications(user);

        // ASSERT
        assertFalse(result);
    }

    @Test
    void canShareCollectionOfPublications_shouldReturnFalse_whenUserHasNoRoles() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of());

        // ACT
        boolean result = policy.canShareCollectionOfPublications(user);

        // ASSERT
        assertFalse(result);
    }

    // -------------------------------------------------------------------------
    // canMakeCollectionPublicUntil
    // -------------------------------------------------------------------------

    @Test
    void canMakeCollectionPublicUntil_shouldReturnTrue_whenUserHasNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        // ACT
        boolean result = policy.canMakeCollectionPublicUntil(user);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void canMakeCollectionPublicUntil_shouldReturnFalse_whenUserDoesNotHaveNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        // ACT
        boolean result = policy.canMakeCollectionPublicUntil(user);

        // ASSERT
        assertFalse(result);
    }

    @Test
    void canMakeCollectionPublicUntil_shouldReturnFalse_whenUserHasNoRoles() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of());

        // ACT
        boolean result = policy.canMakeCollectionPublicUntil(user);

        // ASSERT
        assertFalse(result);
    }

    // -------------------------------------------------------------------------
    // canViewAllCollections
    // -------------------------------------------------------------------------

    @Test
    void canViewAllCollections_shouldReturnTrue_whenUserHasAdminRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        // ACT
        boolean result = policy.canViewAllCollections(user);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void canViewAllCollections_shouldReturnFalse_whenUserHasNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        // ACT
        boolean result = policy.canViewAllCollections(user);

        // ASSERT
        assertFalse(result);
    }

    @Test
    void canViewAllCollections_shouldReturnFalse_whenUserHasNoRoles() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of());

        // ACT
        boolean result = policy.canViewAllCollections(user);

        // ASSERT
        assertFalse(result);
    }

// -------------------------------------------------------------------------
// canViewOwnCollections
// -------------------------------------------------------------------------

    @Test
    void canViewOwnCollections_shouldReturnTrue_whenUserHasNormalUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        // ACT
        boolean result = policy.canViewOwnCollections(user);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void canViewOwnCollections_shouldReturnFalse_whenUserHasAdminUserRole() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        // ACT
        boolean result = policy.canViewOwnCollections(user);

        // ASSERT
        assertFalse(result);
    }

    @Test
    void canViewOwnCollections_shouldReturnFalse_whenUserHasNoRoles() {
        // ARRANGE
        User user = mock(User.class);
        when(user.getUserRoles()).thenReturn(Set.of());

        // ACT
        boolean result = policy.canViewOwnCollections(user);

        // ASSERT
        assertFalse(result);
    }

// -------------------------------------------------------------------------
// canAccessCollection
// -------------------------------------------------------------------------

    @Test
    void canAccessCollection_shouldReturnTrue_whenUserIsOwner() {
        // ARRANGE
        UserId ownerId = mock(UserId.class);
        User user = mock(User.class);
        when(user.id()).thenReturn(ownerId);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        // ACT
        boolean result = policy.canAccessCollection(user, ownerId);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void canAccessCollection_shouldReturnTrue_whenUserIsAdmin() {
        // ARRANGE
        UserId ownerId = mock(UserId.class);
        UserId requestingUserId = mock(UserId.class);
        User user = mock(User.class);
        when(user.id()).thenReturn(requestingUserId);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.ADMIN));

        // ACT
        boolean result = policy.canAccessCollection(user, ownerId);

        // ASSERT
        assertTrue(result);
    }

    @Test
    void canAccessCollection_shouldReturnFalse_whenUserIsNeitherOwnerNorAdmin() {
        // ARRANGE
        UserId ownerId = mock(UserId.class);
        UserId requestingUserId = mock(UserId.class);
        User user = mock(User.class);
        when(user.id()).thenReturn(requestingUserId);
        when(user.getUserRoles()).thenReturn(Set.of(UserRole.NORMAL_USER));

        // ACT
        boolean result = policy.canAccessCollection(user, ownerId);

        // ASSERT
        assertFalse(result);
    }
}