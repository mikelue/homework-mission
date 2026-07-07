package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.LoginResponse;
import com.example.demo.model.MissionType;
import com.example.demo.model.User;
import com.example.demo.repository.MissionRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final MissionInitializationService missionInitializationService;
    private final MissionService missionService;

	@Autowired
	private LoginRecordService loginRecordService;

	@Autowired
    private MissionRepository missionRepository;

    public LoginService(
            MissionInitializationService missionInitializationService,
            MissionService missionService
	) {
        this.missionInitializationService = missionInitializationService;
        this.missionService = missionService;
    }

    public LoginResponse login(LoginRequest request, HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse) {
		var loginResult = loginRecordService.login(
			request, httpServletRequest, httpServletResponse
		);
		var user = loginResult.getT2();

        if (!Boolean.TRUE.equals(user.getHasMission())) {
            missionInitializationService.initializeMissions(
				user.getId(),
				() -> markRefreshAndUpdateMission(user)
			);

			return loginResult.getT1();
        }

		markRefreshAndUpdateMission(user);
		return loginResult.getT1();
    }

	private void markRefreshAndUpdateMission(User user)
	{
		var hasMarked = missionRepository.markRefreshedForPendingMission(
			user.getId(), MissionType.CONSECUTIVE_LOGIN.name()
		);

		if (hasMarked == 1) {
			missionService.updateConsecutiveLogin(user.getId());
		}
	}
}
