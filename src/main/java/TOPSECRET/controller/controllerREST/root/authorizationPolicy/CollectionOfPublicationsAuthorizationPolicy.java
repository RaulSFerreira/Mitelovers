package TOPSECRET.controller.controllerREST.root.authorizationPolicy;

import TOPSECRET.domain.Enum.UserRole;
import TOPSECRET.domain.User.User;
import TOPSECRET.domain.ValueObjects.UserId;
import org.springframework.stereotype.Component;

/**
 * Authorization policy responsible for determining whether a user is allowed
 * to perform collection of publications-related operations.
 *
 * <p>This policy encapsulates the business rule that only users with the
 * {@link UserRole#NORMAL_USER} role are permitted to
 * manage collections of publications.</p>
 */
@Component
public class CollectionOfPublicationsAuthorizationPolicy {

    /**
     * Determines whether the given user is authorized to create a collection of publications.
     *
     * @param user the user requesting the operation; must not be {@code null}
     * @return {@code true} if the user holds the {@link UserRole#NORMAL_USER} role,
     * {@code false} otherwise
     * @throws NullPointerException if {@code user} is {@code null}
     */
    public boolean canCreateCollectionOfPublications(User user) {
        return user.getUserRoles().contains(UserRole.NORMAL_USER);
    }

    /**
     * Determines whether the given user is authorized to share a collection of publications.
     *
     * @param user the user requesting the operation; must not be {@code null}
     * @return {@code true} if the user holds the {@link UserRole#NORMAL_USER} role,
     * {@code false} otherwise
     * @throws NullPointerException if {@code user} is {@code null}
     */
    public boolean canShareCollectionOfPublications(User user) {
        return user.getUserRoles().contains(UserRole.NORMAL_USER);
    }

    /**
     * Determines whether the given user is authorized to make a collection of publications
     * public until a specified date and time.
     *
     * @param user the user requesting the operation; must not be {@code null}
     * @return {@code true} if the user holds the {@link UserRole#NORMAL_USER} role,
     * {@code false} otherwise
     * @throws NullPointerException if {@code user} is {@code null}
     */
    public boolean canMakeCollectionPublicUntil(User user) {
        return user.getUserRoles().contains(UserRole.NORMAL_USER);
    }

    /**
     * Determines whether the given user is authorized to view all collection of publications.
     *
     * @param user the user requesting the operation; must not be {@code null}
     * @return {@code true} if the user holds the {@link UserRole#ADMIN} role,
     * {@code false} otherwise
     * @throws NullPointerException if {@code user} is {@code null}
     */
    public boolean canViewAllCollections(User user) {
        return user.getUserRoles().contains(UserRole.ADMIN);
    }

    /**
     * Determines whether the given user is authorized to view their own collections.
     *
     * @param user the user requesting the operation; must not be {@code null}
     * @return {@code true} if the user holds the {@link UserRole#NORMAL_USER} role,
     * {@code false} otherwise
     * @throws NullPointerException if {@code user} is {@code null}
     */
    public boolean canViewOwnCollections(User user) {
        return user.getUserRoles().contains(UserRole.NORMAL_USER);
    }

    /**
     * Determines whether the requesting user is authorized to access a specific
     * collection of publications.
     *
     * <p>Access is granted if the requesting user is the owner of the collection
     * or holds the {@link UserRole#ADMIN} role.</p>
     *
     * @param requestingUser the user attempting the operation; must not be {@code null}
     * @param ownerId        the identifier of the collection owner; must not be {@code null}
     * @return {@code true} if the requesting user is the owner or has the {@code ADMIN} role,
     * {@code false} otherwise
     * @throws NullPointerException if {@code requestingUser} or {@code ownerId} is {@code null}
     */
    public boolean canAccessCollection(User requestingUser, UserId ownerId) {
        boolean isOwner = requestingUser.id().equals(ownerId);
        boolean isAdmin = requestingUser.getUserRoles().contains(UserRole.ADMIN);
        return isOwner || isAdmin;
    }
}
