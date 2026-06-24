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

public class ParticipationControllerTest extends VotelyControllerTestBase {

    @Autowired
    private PollController pollController;
    @Autowired
    private ParticipationController participationController;

    @BeforeEach
    @Override
    public void beforeEach() {
        super.beforeEach();
    }

    private CreatePollDto samplePoll(String title) {
        return new CreatePollDto(
                title,
                "some description",
                Instant.now().plus(7, ChronoUnit.DAYS),
                List.of(
                        new CreateQuestionDto("Do you like pizza?", AnswerType.BOOLEAN),
                        new CreateQuestionDto("Rate the food", AnswerType.NUMERIC),
                        new CreateQuestionDto("Any comments?", AnswerType.PLAIN_TEXT)
                )
        );
    }

    private PollDto createPollAsUser1() {
        authenticateAsUser1();
        return pollController.createPoll(samplePoll("Poll1"));
    }

    private SubmitPollDto sampleSubmission(PollDto poll) {
        long booleanQId = poll.questions().get(0).id();
        long numericQId = poll.questions().get(1).id();
        long textQId = poll.questions().get(2).id();
        return new SubmitPollDto(List.of(
                new AnswerInputDto(booleanQId, null, true, null),
                new AnswerInputDto(numericQId, null, null, 4),
                new AnswerInputDto(textQId, "tasty", null, null)
        ));
    }

    @Test
    public void testInviteUser() {
        PollDto poll = createPollAsUser1();

        participationController.inviteUser(new InviteUserDto("user2"), poll.id());

        authenticateAsUser2();
        List<PollDto> pending = participationController.getPendingPolls();
        assertEquals(1, pending.size());
        assertEquals("Poll1", pending.get(0).title());
    }

    @Test
    public void testInviteSelfNotAllowed() {
        PollDto poll = createPollAsUser1();
        assertThrows(ResponseStatusException.class, () ->
                participationController.inviteUser(new InviteUserDto("user1"), poll.id()));
    }

    @Test
    public void testInviteUserTwice() {
        PollDto poll = createPollAsUser1();
        participationController.inviteUser(new InviteUserDto("user2"), poll.id());

        assertThrows(ResponseStatusException.class, () ->
                participationController.inviteUser(new InviteUserDto("user2"), poll.id()));
    }

    @Test
    public void testInviteNonExistentUser() {
        PollDto poll = createPollAsUser1();
        assertThrows(ResponseStatusException.class, () ->
                participationController.inviteUser(new InviteUserDto("ghost"), poll.id()));
    }

    @Test
    public void testSubmitPoll() {
        PollDto poll = createPollAsUser1();
        participationController.inviteUser(new InviteUserDto("user2"), poll.id());

        authenticateAsUser2();
        participationController.submitPoll(poll.id(), sampleSubmission(poll));

        List<PollDto> pending = participationController.getPendingPolls();
        assertTrue(pending.isEmpty());
    }

    @Test
    public void testSubmitWithoutInvitation() {
        PollDto poll = createPollAsUser1();

        authenticateAsUser2();
        assertThrows(ResponseStatusException.class, () ->
                participationController.submitPoll(poll.id(), sampleSubmission(poll)));
    }

    @Test
    public void testSubmitTwice() {
        PollDto poll = createPollAsUser1();
        participationController.inviteUser(new InviteUserDto("user2"), poll.id());

        authenticateAsUser2();
        participationController.submitPoll(poll.id(), sampleSubmission(poll));

        assertThrows(ResponseStatusException.class, () ->
                participationController.submitPoll(poll.id(), sampleSubmission(poll)));
    }

    @Test
    public void testSubmitAfterFinish() {
        PollDto poll = createPollAsUser1();
        participationController.inviteUser(new InviteUserDto("user2"), poll.id());
        pollController.finishPoll(poll.id());

        authenticateAsUser2();
        assertThrows(ResponseStatusException.class, () ->
                participationController.submitPoll(poll.id(), sampleSubmission(poll)));
    }

    @Test
    public void testIndividualResults() {
        PollDto poll = createPollAsUser1();
        participationController.inviteUser(new InviteUserDto("user2"), poll.id());

        authenticateAsUser2();
        participationController.submitPoll(poll.id(), sampleSubmission(poll));

        authenticateAsUser1();
        pollController.finishPoll(poll.id());

        List<ParticipantSubmissionDto> results =
                participationController.getIndividualResults(poll.id());

        assertEquals(1, results.size());
        assertEquals("user2", results.get(0).username());
        assertEquals(3, results.get(0).answers().size());
        assertTrue(results.get(0).answers().stream()
                .anyMatch(a -> Boolean.TRUE.equals(a.booleanValue())));
        assertTrue(results.get(0).answers().stream()
                .anyMatch(a -> Integer.valueOf(4).equals(a.numericValue())));
        assertTrue(results.get(0).answers().stream()
                .anyMatch(a -> "tasty".equals(a.textValue())));
    }

    @Test
    public void testIndividualResultsBeforeFinish() {
        PollDto poll = createPollAsUser1();
        participationController.inviteUser(new InviteUserDto("user2"), poll.id());

        authenticateAsUser2();
        participationController.submitPoll(poll.id(), sampleSubmission(poll));

        authenticateAsUser1();
        assertThrows(ResponseStatusException.class, () ->
                participationController.getIndividualResults(poll.id()));
    }

    @Test
    public void testIndividualResultsByNonCreator() {
        PollDto poll = createPollAsUser1();
        pollController.finishPoll(poll.id());

        authenticateAsUser2();
        assertThrows(ResponseStatusException.class, () ->
                participationController.getIndividualResults(poll.id()));
    }

    @Test
    public void testAggregateResults() {
        PollDto poll = createPollAsUser1();
        participationController.inviteUser(new InviteUserDto("user2"), poll.id());

        authenticateAsUser2();
        participationController.submitPoll(poll.id(), sampleSubmission(poll));

        authenticateAsUser1();
        pollController.finishPoll(poll.id());

        List<QuestionAggregateDto> aggregates =
                participationController.getAggregateResults(poll.id());

        assertEquals(3, aggregates.size());

        QuestionAggregateDto boolAgg = aggregates.stream()
                .filter(a -> a.answerType() == AnswerType.BOOLEAN)
                .findFirst().orElseThrow();
        assertEquals(1L, boolAgg.booleanYesCount());
        assertEquals(0L, boolAgg.booleanNoCount());

        QuestionAggregateDto numAgg = aggregates.stream()
                .filter(a -> a.answerType() == AnswerType.NUMERIC)
                .findFirst().orElseThrow();
        assertEquals(4.0, numAgg.numericAverage());
    }

    @Test
    public void testAggregateResultsBeforeFinish() {
        PollDto poll = createPollAsUser1();

        assertThrows(ResponseStatusException.class, () ->
                participationController.getAggregateResults(poll.id()));
    }

    @Test
    public void testAggregateResultsByNonCreator() {
        PollDto poll = createPollAsUser1();
        pollController.finishPoll(poll.id());

        authenticateAsUser2();
        assertThrows(ResponseStatusException.class, () ->
                participationController.getAggregateResults(poll.id()));
    }
}
