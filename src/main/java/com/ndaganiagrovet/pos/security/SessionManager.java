package com.ndaganiagrovet.pos.security;

import com.ndaganiagrovet.pos.model.User;
import com.ndaganiagrovet.pos.model.UserRole;

/**
 * Holds the currently authenticated user session and enforces role-based permissions.
 */
public final class SessionManager {

    private static User currentUser;

    private SessionManager() {
    }

    /**
     * Stores the authenticated user for the active session.
     *
     * @param user the authenticated user
     */
    public static void login(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Authenticated user cannot be null.");
        }
        currentUser = user;
    }

    /**
     * Clears the current authenticated session.
     */
    public static void logout() {
        currentUser = null;
    }

    /**
     * Returns the currently authenticated user, or null if not logged in.
     *
     * @return the current User or null
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Checks whether a user is currently logged in.
     *
     * @return true if a session is active
     */
    public static boolean isAuthenticated() {
        return currentUser != null;
    }

    /**
     * Checks whether the active user has any of the specified roles.
     *
     * @param allowedRoles roles permitted to perform an action
     * @return true if the current user's role is in allowedRoles
     */
    public static boolean hasAnyRole(UserRole... allowedRoles) {
        if (currentUser == null || currentUser.getRole() == null || allowedRoles == null) {
            return false;
        }
        for (UserRole role : allowedRoles) {
            if (currentUser.getRole() == role) {
                return true;
            }
        }
        return false;
    }

    public static boolean canSell() {
        return hasAnyRole(UserRole.CASHIER, UserRole.SUPERVISOR, UserRole.ADMIN);
    }

    public static boolean canViewStock() {
        return hasAnyRole(UserRole.SUPERVISOR, UserRole.ADMIN);
    }

    public static boolean canSyncHeadOffice() {
        return hasAnyRole(UserRole.SUPERVISOR, UserRole.ADMIN);
    }

    public static boolean canOpenBackOffice() {
        return hasAnyRole(UserRole.SUPERVISOR, UserRole.ADMIN);
    }

    public static boolean canManageAdmin() {
        return hasAnyRole(UserRole.ADMIN);
    }
}
