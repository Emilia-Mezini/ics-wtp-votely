package oth.ics.wtp.votely.backend.dtos;

import oth.ics.wtp.votely.backend.entities.AnswerType;

public record QuestionAggregateDto(long questionId, String questionString, AnswerType answerType,Double numericAverage,Long booleanYesCount, Long booleanNoCount) {}

