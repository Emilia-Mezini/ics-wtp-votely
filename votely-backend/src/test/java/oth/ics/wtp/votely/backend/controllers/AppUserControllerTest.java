package oth.ics.wtp.votely.backend.controllers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;
import oth.ics.wtp.votely.backend.dtos.*;
import oth.ics.wtp.votely.backend.entities.AnswerType;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;


public class AppUserControllerTest extends VotelyControllerTestBase {
    @Autowired
    private AppUserController userController;
    @Autowired
    private PollController pollController;
    @Autowired
    private ParticipationController participationController;

    @BeforeEach
    @Override
    public void beforeEach() {
        super.beforeEach();
    }


    @Test
    public void testCreateList() {
        userController.createUser(new CreateAppUserDto("user13", "12332", List.of(USER)));
        List<AppUserDto> users = userController.listUsers();

        assertTrue(users.stream().anyMatch(u -> u.username().equals("user13")
                && u.roles().contains(USER)));
        assertTrue(users.stream().anyMatch(u -> u.username().equals("user1")));
        assertTrue(users.stream().anyMatch(u -> u.username().equals("user2")));
    }

    @Test
    public void testUniqueName() {
        userController.createUser(new CreateAppUserDto("user13", "12332", List.of(USER)));
        assertThrows(ResponseStatusException.class, () ->
                userController.createUser(new CreateAppUserDto("user13", "12332", List.of(USER))));
    }

    @Test
    public void testGetCurrent() {
        assertThrows(ResponseStatusException.class, () -> userController.getCurrentUser());

        authenticateAsUser1();
        assertEquals("user1", userController.getCurrentUser().username());
    }

    @Test
    public void testDelete() {
        userController.createUser(new CreateAppUserDto("user13", "12332", List.of(USER)));

        List<AppUserDto> usersBefore = userController.listUsers();
        assertTrue(usersBefore.stream().anyMatch(u -> u.username().equals("user13")));

        userController.deleteUser("user13");

        List<AppUserDto> usersAfter = userController.listUsers();
        assertFalse(usersAfter.stream().anyMatch(u -> u.username().equals("user13")));
    }

    @Test
    public void testDeleteCascadesCreatedPolls() {
        authenticateAsUser1();
        long pollId = pollController.createPoll(new CreatePollDto(
                "CascadeTest", "desc",
                Instant.now().plus(7, ChronoUnit.DAYS),
                List.of(new CreateQuestionDto("Q1?", AnswerType.BOOLEAN))
        )).id();

        userController.deleteUser("user1");

        assertThrows(ResponseStatusException.class, () -> pollController.getPoll(pollId));
    }

    @Test
    public void testStatisticsEmpty() {
        authenticateAsUser1();
        UserStatisticsDto stats = userController.getMyStatistics();
        assertEquals(0, stats.pollsCreated());
        assertEquals(0, stats.pollsParticipated());
        assertEquals(0, stats.pollsFinished());
        assertEquals(0, stats.pendingInvitations());
    }

    @Test
    public void testStatisticsWithActivity() {
        authenticateAsUser1();
        CreatePollDto poll1 = new CreatePollDto("Poll1", "desc",
                Instant.now().plus(7, ChronoUnit.DAYS),
                List.of(new CreateQuestionDto("Q1?", AnswerType.BOOLEAN)));
        CreatePollDto poll2 = new CreatePollDto("Poll2", "desc",
                Instant.now().plus(7, ChronoUnit.DAYS),
                List.of(new CreateQuestionDto("Q1?", AnswerType.BOOLEAN)));
        PollDto created1 = pollController.createPoll(poll1);
        pollController.createPoll(poll2);
        pollController.finishPoll(created1.id());

        authenticateAsUser2();
        CreatePollDto user2Poll = new CreatePollDto("Poll3", "desc",
                Instant.now().plus(7, ChronoUnit.DAYS),
                List.of(new CreateQuestionDto("Like it?", AnswerType.BOOLEAN)));
        PollDto poll3 = pollController.createPoll(user2Poll);
        participationController.inviteUser(new InviteUserDto("user1"), poll3.id());

        CreatePollDto user2Poll2 = new CreatePollDto("Poll4", "desc",
                Instant.now().plus(7, ChronoUnit.DAYS),
                List.of(new CreateQuestionDto("Other?", AnswerType.BOOLEAN)));
        PollDto poll4 = pollController.createPoll(user2Poll2);
        participationController.inviteUser(new InviteUserDto("user1"), poll4.id());

        authenticateAsUser1();
        long booleanQId = poll3.questions().get(0).id();
        participationController.submitPoll(poll3.id(),
                new SubmitPollDto(List.of(new AnswerInputDto(booleanQId, null, true, null))));

        UserStatisticsDto stats = userController.getMyStatistics();
        assertEquals(2, stats.pollsCreated());
        assertEquals(1, stats.pollsParticipated());
        assertEquals(1, stats.pollsFinished());
        assertEquals(1, stats.pendingInvitations());
    }
}