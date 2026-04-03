package com.finance.dashboard.security;

import com.finance.dashboard.entity.Role;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.entity.UserStatus;
import com.finance.dashboard.exception.ApiException;
import com.finance.dashboard.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Component
public class MockAuthInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;

    public MockAuthInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        String rawUserId = request.getHeader("X-USER-ID");
        if (rawUserId == null || rawUserId.isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Missing X-USER-ID header");
        }

        long userId;
        try {
            userId = Long.parseLong(rawUserId);
        } catch (NumberFormatException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid X-USER-ID header");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Inactive users cannot access the system");
        }

        RequestContext.setCurrentUser(user);

        RequireRoles rolesAnnotation = method.getMethodAnnotation(RequireRoles.class);
        if (rolesAnnotation == null) {
            rolesAnnotation = method.getBeanType().getAnnotation(RequireRoles.class);
        }
        if (rolesAnnotation == null) {
            return true;
        }

        Set<Role> allowed = new HashSet<>(Arrays.asList(rolesAnnotation.value()));
        if (!allowed.contains(user.getRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "User role is not allowed for this action");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        RequestContext.clear();
    }
}
