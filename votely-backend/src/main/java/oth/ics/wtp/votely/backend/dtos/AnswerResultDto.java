package oth.ics.wtp.votely.backend.dtos;

import oth.ics.wtp.votely.backend.entities.AnswerType;

public record AnswerResultDto(long questionId, String questionString, AnswerType answerType,String textValue, Boolean booleanValue, Integer numericValue) {}

