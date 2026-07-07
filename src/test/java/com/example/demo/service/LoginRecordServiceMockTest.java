package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.model.User;
import com.example.demo.model.UserLoginRecord;
import com.example.demo.repository.UserLoginRecordRepository;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mockit.Expectations;
import mockit.Injectable;
import mockit.Tested;
import mockit.Verifications;
import mockit.integration.junit5.JMockitExtension;
import reactor.util.function.Tuple2;

@ExtendWith(JMockitExtension.class)
class LoginRecordServiceMockTest {

    @Tested
    private LoginRecordService loginRecordService;

    @Injectable
    private UserRepository userRepository;

    @Injectable
    private UserLoginRecordRepository userLoginRecordRepository;

    @Injectable
    private PasswordEncoder passwordEncoder;

    @Injectable
    private SecurityContextRepository securityContextRepository;

    @Injectable
    private MissionInitializationService missionInitializationService;

    @Injectable
    private MissionService missionService;

    @Injectable
    private HttpServletRequest httpServletRequest;

    @Injectable
    private HttpServletResponse httpServletResponse;

    @Injectable
    private HttpSession httpSession;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void loginUpdatesFirstLoginTimeAndReturnsLoginResponse() {
        User user = User.builder()
                .id(7L)
                .account("mike")
                .password("encoded-password")
                .build();
        Instant loggedInAt = Instant.parse("2026-07-07T07:07:07Z");
        UserLoginRecord loginRecord = UserLoginRecord.builder()
                .id(11L)
                .user(user)
                .loginDate(LocalDate.of(2026, 7, 7))
                .loggedInAt(loggedInAt)
                .build();

        new Expectations() {{
            userRepository.findByAccount("mike");
            result = Optional.of(user);

            passwordEncoder.matches("password", "encoded-password");
            result = true;

            userLoginRecordRepository.findByUserIdAndLoginDate(7L, (LocalDate) any);
            result = Optional.of(loginRecord);

            httpServletRequest.getSession(true);
            result = httpSession;

            httpSession.getId();
            result = "session-123";
        }};

        Tuple2<LoginResponse, User> result = loginRecordService.login(
                new LoginRequest("  mike  ", "  password  "),
                httpServletRequest,
                httpServletResponse);

        assertEquals(7L, result.getT1().id());
        assertEquals(loggedInAt, result.getT1().time());
        assertEquals("session-123", result.getT1().sessionId());
        assertSame(user, result.getT2());

        new Verifications() {{
            Instant capturedInstant;
            LocalDate capturedDate;

            userLoginRecordRepository.upsertLoginRecord(7L, capturedInstant = withCapture(), capturedDate = withCapture());
            times = 1;

            assertEquals(capturedInstant.atZone(ZoneOffset.UTC).toLocalDate(), capturedDate);

            userRepository.updateFirstLoginTimeIfNull(7L);
            times = 1;

            httpSession.setAttribute("userId", 7L);
            times = 1;

            httpSession.setAttribute("account", "mike");
            times = 1;

            securityContextRepository.saveContext(withNotNull(), httpServletRequest, httpServletResponse);
            times = 1;
        }};
    }

    @Test
    void loginThrowsUnauthorizedWhenPasswordDoesNotMatch() {
        User user = User.builder()
                .id(9L)
                .account("mike")
                .password("encoded-password")
                .build();

        new Expectations() {{
            userRepository.findByAccount("mike");
            result = Optional.of(user);

            passwordEncoder.matches("password", "encoded-password");
            result = false;
        }};

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> loginRecordService.login(
                        new LoginRequest("mike", "password"),
                        httpServletRequest,
                        httpServletResponse));

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());

        new Verifications() {{
            userLoginRecordRepository.upsertLoginRecord(anyLong, (Instant) any, (LocalDate) any);
            times = 0;

            securityContextRepository.saveContext(withNotNull(), httpServletRequest, httpServletResponse);
            times = 0;
        }};
    }
}
