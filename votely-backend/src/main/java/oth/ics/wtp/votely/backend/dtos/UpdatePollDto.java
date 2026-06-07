package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record UpdatePollDto(@NotEmpty String title, String description,@NotNull Instant dueDate){}
