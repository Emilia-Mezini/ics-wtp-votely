package oth.ics.wtp.votely.backend.dtos;

import oth.ics.wtp.votely.backend.entities.AnswerType;

public record QuestionDto( long id,  String questionString,  AnswerType answerType) {}
