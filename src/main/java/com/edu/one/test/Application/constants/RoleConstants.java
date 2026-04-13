package com.edu.one.test.Application.constants;

public class RoleConstants {
    public static final String AUTHENTICATED = "isAuthenticated()";
    public static final String ADMIN_OR_MODERATOR = "hasAnyRole('ADMIN', 'MODERATOR')";
    public static final String ADMIN_ONLY = "hasRole('ADMIN')";
}
