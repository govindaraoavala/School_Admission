package com.admitease.util;

import com.admitease.enums.Role;
import com.admitease.model.User;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.util.UUID;

public class SecurityUtils {

    public static User getCurrentUser(Authentication auth) {
        return (User) auth.getPrincipal();
    }

    /**
     * Returns the school ID the caller is allowed to use.
     * SUPER_ADMIN may pass any schoolId; all other roles are locked to their own school.
     * Throws AccessDeniedException if a non-admin tries to access a different school.
     */
    public static UUID resolveSchoolId(Authentication auth, UUID requestedSchoolId) {
        User user = getCurrentUser(auth);

        if (user.getRole() == Role.SUPER_ADMIN) {
            return requestedSchoolId;
        }

        if (user.getSchool() == null) {
            throw new AccessDeniedException("User is not associated with any school");
        }

        UUID userSchoolId = user.getSchool().getId();

        if (requestedSchoolId != null && !userSchoolId.equals(requestedSchoolId)) {
            throw new AccessDeniedException("Access denied: you do not belong to this school");
        }

        return userSchoolId;
    }
}
