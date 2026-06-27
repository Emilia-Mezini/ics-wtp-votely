package oth.ics.wtp.votely.backend.dtos;

import java.time.Instant;
import java.util.List;

public record PollDto(long id, String title, String description, Instant dueDate, boolean finished,String creator, List<QuestionDto> questions) {}

