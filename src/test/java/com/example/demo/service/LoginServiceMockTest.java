package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.model.User;
import com.example.demo.repository.MissionRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mockit.Expectations;
import mockit.Injectable;
import mockit.Tested;
import mockit.Verifications;
import mockit.integration.junit5.JMockitExtension;
import reactor.util.function.Tuples;

@ExtendWith(JMockitExtension.class)
class LoginServiceMockTest {

    @Tested
    private LoginService loginService;

    @Injectable
    private MissionInitializationService missionInitializationService;

    @Injectable
    private MissionService missionService;

    @Injectable
    private LoginRecordService loginRecordService;

    @Injectable
    private MissionRepository missionRepository;

    @Injectable
    private HttpServletRequest httpServletRequest;

    @Injectable
    private HttpServletResponse httpServletResponse;

    @Test
    void loginInitializesMissionsWhenUserHasNoMission() {
        User user = User.builder().id(21L).hasMission(false).build();
        LoginResponse response = new LoginResponse(21L, Instant.parse("2026-07-07T12:00:00Z"), "session-a");

        new Expectations() {{
            loginRecordService.login((LoginRequest) any, httpServletRequest, httpServletResponse);
            result = Tuples.of(response, user);
        }};

        LoginResponse result = loginService.login(new LoginRequest("mike", "pw"), httpServletRequest, httpServletResponse);

        assertSame(response, result);

        new Verifications() {{
            missionInitializationService.initializeMissions(21L, (Runnable) any);
            times = 1;

            missionService.updateConsecutiveLogin(anyLong);
            times = 0;
        }};
    }

    @Test
    void loginUpdatesConsecutiveMissionWhenRefreshWasMarked() {
        User user = User.builder().id(22L).hasMission(true).build();
        LoginResponse response = new LoginResponse(22L, Instant.parse("2026-07-07T12:00:00Z"), "session-b");

        new Expectations() {{
            loginRecordService.login((LoginRequest) any, httpServletRequest, httpServletResponse);
            result = Tuples.of(response, user);

            missionRepository.markRefreshedForPendingMission(22L, "CONSECUTIVE_LOGIN");
            result = 1;
        }};

        LoginResponse result = loginService.login(new LoginRequest("mike", "pw"), httpServletRequest, httpServletResponse);

        assertSame(response, result);

        new Verifications() {{
            missionService.updateConsecutiveLogin(22L);
            times = 1;
        }};
    }
}
