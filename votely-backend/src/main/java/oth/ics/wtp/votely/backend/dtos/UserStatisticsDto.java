package oth.ics.wtp.votely.backend.dtos;

public record UserStatisticsDto(long pollsCreated, long pollsParticipated,
                                long pollsFinished, long pendingInvitations) {}