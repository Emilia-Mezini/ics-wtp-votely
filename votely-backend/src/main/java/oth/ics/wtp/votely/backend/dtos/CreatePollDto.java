package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;

public record CreatePollDto(@NotEmpty String title, String description, @NotNull Instant dueDate, @NotEmpty List<CreateQuestionDto> questions){}

