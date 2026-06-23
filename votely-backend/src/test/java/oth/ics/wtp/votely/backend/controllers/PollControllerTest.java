package oth.ics.wtp.votely.backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;
import oth.ics.wtp.votely.backend.dtos.CreatePollDto;
import oth.ics.wtp.votely.backend.dtos.CreateQuestionDto;
import oth.ics.wtp.votely.backend.dtos.PollDto;
import oth.ics.wtp.votely.backend.dtos.UpdatePollDto;
import oth.ics.wtp.votely.backend.entities.AnswerType;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class PollControllerTest  extends VotelyControllerTestBase {
    @Autowired
    private PollController pollController;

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

    @Test
    public void testCreateAndGet() {
        authenticateAsUser1();
        PollDto created = pollController.createPoll(samplePoll("Poll1"));

        assertEquals("Poll1", created.title());
        assertEquals("some description", created.description());
        assertFalse(created.finished());
        assertEquals(3, created.questions().size());

        PollDto fetched = pollController.getPoll(created.id());
        assertEquals(created.id(), fetched.id());
        assertEquals("Poll1", fetched.title());
    }

    @Test
    public void testUniqueTitle() {
        authenticateAsUser1();
        pollController.createPoll(samplePoll("Poll1"));

        assertThrows(ResponseStatusException.class, () ->
                pollController.createPoll(samplePoll("Poll1")));
    }

    @Test
    public void testGetMyPolls() {
        authenticateAsUser1();
        pollController.createPoll(samplePoll("Poll1"));
        pollController.createPoll(samplePoll("Poll2"));

        authenticateAsUser2();
        pollController.createPoll(samplePoll("Poll3"));

        authenticateAsUser1();
        List<PollDto> user1Polls = pollController.getMyPolls();
        assertEquals(2, user1Polls.size());
        assertTrue(user1Polls.stream().anyMatch(p -> p.title().equals("Poll1")));
        assertTrue(user1Polls.stream().anyMatch(p -> p.title().equals("Poll2")));

        authenticateAsUser2();
        List<PollDto> user2Polls = pollController.getMyPolls();
        assertEquals(1, user2Polls.size());
        assertEquals("Poll3", user2Polls.get(0).title());
    }

    @Test
    public void testGetPollNotFound() {
        authenticateAsUser1();
        assertThrows(ResponseStatusException.class, () -> pollController.getPoll(9999L));
    }

    @Test
    public void testUpdatePoll() {
        authenticateAsUser1();
        long id = pollController.createPoll(samplePoll("Poll1")).id();

        Instant newDueDate = Instant.now().plus(14, ChronoUnit.DAYS);
        PollDto updated = pollController.updatePoll(id,
                new UpdatePollDto("Poll1-Updated", "new description", newDueDate));

        assertEquals("Poll1-Updated", updated.title());
        assertEquals("new description", updated.description());
    }

    @Test
    public void testUpdatePollByNonCreator() {
        authenticateAsUser1();
        long id = pollController.createPoll(samplePoll("Poll1")).id();

        authenticateAsUser2();
        assertThrows(ResponseStatusException.class, () ->
                pollController.updatePoll(id,
                        new UpdatePollDto("hacked", "hacked", Instant.now().plus(1, ChronoUnit.DAYS))));

    }

    @Test
    public void testDeletePoll() {
        authenticateAsUser1();
        long id = pollController.createPoll(samplePoll("Poll1")).id();

        pollController.deletePoll(id);

        assertThrows(ResponseStatusException.class, () -> pollController.getPoll(id));
    }

    @Test
    public void testDeletePollByNonCreator() {
        authenticateAsUser1();
        long id = pollController.createPoll(samplePoll("Poll1")).id();

        authenticateAsUser2();
        assertThrows(ResponseStatusException.class, () -> pollController.deletePoll(id));
    }

    @Test
    public void testFinishPoll() {
        authenticateAsUser1();
        long id = pollController.createPoll(samplePoll("Poll1")).id();

        PollDto finished = pollController.finishPoll(id);
        assertTrue(finished.finished());

        PollDto fetched = pollController.getPoll(id);
        assertTrue(fetched.finished());
    }

    @Test
    public void testFinishPollByNonCreator() {
        authenticateAsUser1();
        long id = pollController.createPoll(samplePoll("Poll1")).id();

        authenticateAsUser2();
        assertThrows(ResponseStatusException.class, () -> pollController.finishPoll(id));
    }
}



