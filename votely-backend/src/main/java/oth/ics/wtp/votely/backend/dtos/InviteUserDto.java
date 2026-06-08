package oth.ics.wtp.votely.backend.dtos;

import jakarta.validation.constraints.NotEmpty;

public record InviteUserDto(@NotEmpty String username) {}
