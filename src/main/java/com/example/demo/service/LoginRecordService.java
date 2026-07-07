package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.model.User;
import com.example.demo.model.UserLoginRecord;
import com.example.demo.repository.UserLoginRecordRepository;
import com.example.demo.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import reactor.util.function.Tuple2;
import reactor.util.function.Tuples;

@Service
public class LoginRecordService {
    private final UserRepository userRepository;
    private final UserLoginRecordRepository userLoginRecordRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityContextRepository securityContextRepository;

    public LoginRecordService(
            UserRepository userRepository,
            UserLoginRecordRepository userLoginRecordRepository,
            PasswordEncoder passwordEncoder,
            SecurityContextRepository securityContextRepository,
            MissionInitializationService missionInitializationService,
            MissionService missionService) {
        this.userRepository = userRepository;
        this.userLoginRecordRepository = userLoginRecordRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityContextRepository = securityContextRepository;
    }

    @Transactional
    public Tuple2<LoginResponse, User> login(LoginRequest request, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        String account = normalizeRequiredField(request.account(), "account");
        String password = normalizeRequiredField(request.password(), "password");

		var now = Instant.now();
        LocalDate loginDate = now.atZone(ZoneOffset.UTC).toLocalDate();

        User user = userRepository.findByAccount(account)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid account or password."));

        authenticate(user, password);

        userLoginRecordRepository.upsertLoginRecord(user.getId(), now, loginDate);
        UserLoginRecord loginRecord = userLoginRecordRepository.findByUserIdAndLoginDate(user.getId(), loginDate)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to persist login record."));
        if (user.getFirstLoginTime() == null) {
            userRepository.updateFirstLoginTimeIfNull(user.getId());
        }

        String sessionId = establishSession(user, httpServletRequest, httpServletResponse);

		return Tuples.of(
			new LoginResponse(user.getId(), loginRecord.getLoggedInAt(), sessionId),
			user
		);
    }

    private String establishSession(User user, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
        HttpSession session = httpServletRequest.getSession(true);
        session.setAttribute("userId", user.getId());
        session.setAttribute("account", user.getAccount());

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                user.getAccount(),
                session.getId(),
                AuthorityUtils.NO_AUTHORITIES));
        SecurityContextHolder.setContext(securityContext);
        securityContextRepository.saveContext(securityContext, httpServletRequest, httpServletResponse);

        return session.getId();
    }

    private User authenticate(User user, String rawPassword) {
        if (user.getPassword() == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid account or password.");
        }
        return user;
    }

    private String normalizeRequiredField(String value, String fieldName) {
        if (value == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required.");
        }

        String trimmedValue = value.trim();
        if (trimmedValue.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required.");
        }
        return trimmedValue;
    }
}
