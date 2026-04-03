package com.finance.dashboard.security;

import com.finance.dashboard.entity.User;

public final class RequestContext {
    private static final ThreadLocal<User> CURRENT_USER = new ThreadLocal<>();

    private RequestContext() {}

    public static void setCurrentUser(User user) {
        CURRENT_USER.set(user);
    }

    public static User getCurrentUser() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
