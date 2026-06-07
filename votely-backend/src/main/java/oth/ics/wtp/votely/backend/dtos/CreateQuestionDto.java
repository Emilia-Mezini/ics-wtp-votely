package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import oth.ics.wtp.votely.backend.entities.AnswerType;

public record CreateQuestionDto( @NotEmpty String questionString, @NotNull AnswerType answerType) {}
