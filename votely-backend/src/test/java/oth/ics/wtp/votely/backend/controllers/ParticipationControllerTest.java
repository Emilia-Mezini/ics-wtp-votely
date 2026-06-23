package oth.ics.wtp.votely.backend.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import oth.ics.wtp.votely.backend.dtos.CreatePollDto;
import oth.ics.wtp.votely.backend.dtos.CreateQuestionDto;
import oth.ics.wtp.votely.backend.entities.AnswerType;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ParticipationControllerTest extends VotelyControllerTestBase {

    @Autowired private PollController pollController;
    @Autowired private ParticipationController participationController;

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







}
