package oth.ics.wtp.votely.backend.dtos;

import java.time.Instant;
import java.util.List;

public record ParticipantSubmissionDto(long participationId, String username, Instant submittedAt, List<AnswerResultDto> answers) {}

