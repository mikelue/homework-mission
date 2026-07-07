package com.example.demo.util;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.server.ResponseStatusException;

@Component
public class SessionContextUtils {

    public Long getCurrentUserId() {
        Object userId = RequestContextHolder.currentRequestAttributes()
                .getAttribute("userId", RequestAttributes.SCOPE_SESSION);

        if (userId instanceof Long value) {
            return value;
        }

        if (userId instanceof Integer value) {
            return value.longValue();
        }

        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session user.");
    }
}
