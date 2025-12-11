package com.team26.project.enums;

import org.springframework.security.core.GrantedAuthority;

public enum UserRoles implements GrantedAuthority {
    TEACHING_SUPPORT("ROLE_TEACHING_SUPPORT"),
    MODULE_STAFF("ROLE_MODULE_STAFF"),
    EXAMS_OFFICER("ROLE_EXAMS_OFFICER"),
    EXTERNAL_EXAMINER("ROLE_EXTERNAL_EXAMINER"),
    MODERATOR("ROLE_MODERATOR"),
    SETTER("ROLE_SETTER"),
    CHECKER("ROLE_CHECKER"),
    MODULE_LEAD("ROLE_MODULE_LEAD"),
    AUTHENTICATED_USER("ROLE_AUTHENTICATED_USER");

    private final String authority;
    UserRoles(String authority) {
        this.authority = authority;
    }
    @Override
    public String getAuthority() {
        return authority;
    }
    public static UserRoles fromAuthorityString(String authorityString) {
        for (UserRoles role : values()) {
            if (role.authority.equals(authorityString)) {
                return role;
            }
        }
        throw new IllegalArgumentException("No authority found for string: " + authorityString);
    }

}
