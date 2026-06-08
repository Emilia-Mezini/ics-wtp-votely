package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record SubmitPollDto(@NotEmpty List<AnswerInputDto> answers) {}
