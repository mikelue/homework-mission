package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.projection.MissionProjection;
import com.example.demo.service.MissionService;
import com.example.demo.util.SessionContextUtils;

@RestController
public class MissionController {

    private final MissionService missionService;
    private final SessionContextUtils sessionContextUtils;

    public MissionController(MissionService missionService, SessionContextUtils sessionContextUtils) {
        this.missionService = missionService;
        this.sessionContextUtils = sessionContextUtils;
    }

    @GetMapping("/missions")
    public List<MissionProjection> getMissions() {
        return missionService.getMissions(sessionContextUtils.getCurrentUserId());
    }
}
