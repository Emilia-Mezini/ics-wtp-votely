package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotNull;

public record AnswerInputDto(@NotNull Long questionId, String textValue, Boolean booleanValue, Integer numericValue){}
