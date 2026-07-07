package com.example.demo.service;

import com.example.demo.model.Mission;
import com.example.demo.model.User;
import com.example.demo.repository.MissionRepository;
import com.example.demo.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import mockit.Expectations;
import mockit.Injectable;
import mockit.Tested;
import mockit.Verifications;
import mockit.integration.junit5.JMockitExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(JMockitExtension.class)
class MissionInitializationServiceMockTest {

    @Tested
    private MissionInitializationService missionInitializationService;

    @Injectable
    private MissionRepository missionRepository;

    @Injectable
    private UserRepository userRepository;

    @Injectable
    private ObjectMapper objectMapper = new ObjectMapper();

    @SuppressWarnings("unchecked")
    @Test
    void initializeMissionsCreatesMissionRowsAndMarksUser() {
        User user = User.builder().id(31L).hasMission(false).build();

        new Expectations() {{
            userRepository.findWithLockById(31L);
            result = Optional.of(user);
        }};

        missionInitializationService.initializeMissions(31L);

        new Verifications() {{
            missionRepository.saveAll((List<Mission>) withNotNull());
            times = 1;

            User savedUser;
            userRepository.save(savedUser = withCapture());
            times = 1;

            assertTrue(savedUser.getHasMission());
        }};
    }

    @SuppressWarnings("unchecked")
    @Test
    void initializeMissionsReturnsEarlyWhenUserAlreadyHasMissions() {
        User user = User.builder().id(31L).hasMission(true).build();

        new Expectations() {{
            userRepository.findWithLockById(31L);
            result = Optional.of(user);
        }};

        missionInitializationService.initializeMissions(31L);

        new Verifications() {{
            missionRepository.saveAll((List<Mission>) any);
            times = 0;

            userRepository.save((User) any);
            times = 0;
        }};
    }

    @SuppressWarnings("unchecked")
	@Test
    void initializeMissionsWithHookRunsOtherProcessAfterInitialization() {
        User user = User.builder().id(33L).hasMission(false).build();
        AtomicBoolean invoked = new AtomicBoolean(false);

        new Expectations() {{
            userRepository.findWithLockById(33L);
            result = Optional.of(user);
        }};

        missionInitializationService.initializeMissions(33L, () -> invoked.set(true));

        assertTrue(invoked.get());

        new Verifications() {{
            missionRepository.saveAll((List<Mission>) withNotNull());
            times = 1;
        }};
    }
}
